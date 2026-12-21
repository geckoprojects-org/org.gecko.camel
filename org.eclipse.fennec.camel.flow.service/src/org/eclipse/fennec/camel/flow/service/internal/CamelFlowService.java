/**
 * Copyright (c) 2012 - 2026 Data In Motion and others.
 * All rights reserved.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Mark Hoffmann - initial API and implementation
 */
package org.eclipse.fennec.camel.flow.service.internal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogPackage;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.catalog.resolver.OsgiCatalogResolver;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.runtime.FlowStatus;
import org.eclipse.fennec.camel.flow.service.api.CamelFlow;
import org.eclipse.fennec.camel.flow.service.model.DeployResult;
import org.eclipse.fennec.camel.flow.service.model.FlowReport;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.osgi.service.resolver.Resolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The service {@link CamelFlow} of the executor this framework runs. It lives in the executor
 * container next to the deployer: it writes the feature file the deployer reads, and it reads the
 * state of the flows from the executor's {@link FlowStatus} services.
 * <p>
 * Exported through Remote Service Admin when the configuration says so (the properties
 * {@code service.exported.interfaces=*} and {@code service.exported.configs=fennec.rest} are
 * component properties, the RSA provider role of emf.services does the rest).
 */
@Component(name = CamelFlowService.PID, configurationPolicy = ConfigurationPolicy.REQUIRE)
@Designate(ocd = CamelFlowService.Config.class)
public final class CamelFlowService implements CamelFlow {

	public static final String PID = "org.eclipse.fennec.camel.flow.service";

	private static final Logger LOG = LoggerFactory.getLogger(CamelFlowService.class);

	@ObjectClassDefinition(name = "Camel flow service", description = "Deploys flows into this executor through its feature file (DDSR service CamelFlow)")
	public @interface Config {

		@AttributeDefinition(description = "The catalog (XMI): a file, or a directory with exactly one *.catalog")
		String catalog() default "/catalog";

		@AttributeDefinition(description = "The target platform of the executor in the catalog; empty: linux-<arch> of this JVM")
		String platform() default "";

		@AttributeDefinition(description = "The id of the executor, the artifact of its feature id")
		String executor() default "executor";

		@AttributeDefinition(description = "The feature of the executor, read by the deployer")
		String feature() default "/feature/executor.json";

		@AttributeDefinition(description = "The values of the feature's variables (read only)")
		String variables() default "/feature/variables.json";

		@AttributeDefinition(description = "Where the deployed flows are kept")
		String flows() default "/feature/flows";
	}

	private final Map<String, FlowStatus> statuses = new ConcurrentHashMap<>();
	private final Resolver resolver;
	private ExecutorFeature executor;

	@Activate
	public CamelFlowService(@Reference Resolver resolver, Config config) throws IOException {
		this.resolver = resolver;
		Path catalogFile = catalogFile(Path.of(config.catalog()));
		Catalog catalog = load(catalogFile);
		String platformName = config.platform().isBlank() ? defaultPlatform() : config.platform();
		TargetPlatform platform = catalog.getPlatforms().stream().filter(p -> platformName.equals(p.getName()))
				.findFirst().orElseThrow(() -> new IllegalArgumentException(
						"The catalog " + catalogFile + " has no platform " + platformName));
		executor = new ExecutorFeature(new ExecutorFeature.Setup(catalog, sha256(catalogFile), platform,
				new OsgiCatalogResolver(this.resolver), config.executor(), Path.of(config.feature()),
				Path.of(config.variables()), Path.of(config.flows())));
		LOG.info("Camel flow service of executor {}: catalog {} ({}), platform {}", config.executor(),
				executor.catalogVersion(), catalogFile, platformName);
	}

	@Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
	void addStatus(FlowStatus status) {
		statuses.put(status.getFlowId(), status);
	}

	void removeStatus(FlowStatus status) {
		statuses.remove(status.getFlowId(), status);
	}

	@Override
	public DeployResult deploy(Flow flow) {
		return executor.deploy(flow);
	}

	@Override
	public DeployResult withdraw(String flowId) {
		return executor.withdraw(flowId);
	}

	@Override
	public FlowReport status(String flowId) {
		return Reports.of(flowId, executor.deployed().get(flowId), flowId == null ? null : statuses.get(flowId));
	}

	@Override
	public List<FlowReport> flows() {
		Map<String, String> ids = new TreeMap<>(executor.deployed());
		statuses.keySet().forEach(id -> ids.putIfAbsent(id, null));
		List<FlowReport> reports = new ArrayList<>();
		for (Entry<String, String> e : ids.entrySet()) {
			reports.add(Reports.of(e.getKey(), e.getValue(), statuses.get(e.getKey())));
		}
		return reports;
	}

	@Override
	public String catalogVersion() {
		return executor.catalogVersion();
	}

	static Path catalogFile(Path path) throws IOException {
		if (!Files.isDirectory(path)) {
			return path;
		}
		try (Stream<Path> files = Files.list(path)) {
			List<Path> catalogs = files.filter(f -> f.getFileName().toString().endsWith(".catalog")).toList();
			if (catalogs.size() != 1) {
				throw new IOException("Expected exactly one *.catalog in " + path + ", found " + catalogs.size());
			}
			return catalogs.get(0);
		}
	}

	static Catalog load(Path file) throws IOException {
		ResourceSet rs = new ResourceSetImpl();
		rs.getPackageRegistry().put(CatalogPackage.eNS_URI, CatalogPackage.eINSTANCE);
		rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("*", new XMIResourceFactoryImpl());
		Resource resource = rs.getResource(URI.createFileURI(file.toAbsolutePath().toString()), true);
		if (resource.getContents().isEmpty() || !(resource.getContents().get(0) instanceof Catalog catalog)) {
			throw new IOException("No catalog in " + file);
		}
		return catalog;
	}

	static String sha256(Path file) throws IOException {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IOException(e);
		}
	}

	static String defaultPlatform() {
		String arch = System.getProperty("os.arch");
		return "linux-" + ("amd64".equals(arch) || "x86_64".equals(arch) ? "x86_64" : "aarch64");
	}
}
