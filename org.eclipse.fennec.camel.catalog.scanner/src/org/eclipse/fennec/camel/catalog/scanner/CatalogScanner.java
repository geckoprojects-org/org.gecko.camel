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
package org.eclipse.fennec.camel.catalog.scanner;

import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.ArtifactOrigin;
import org.eclipse.fennec.camel.catalog.Attribute;
import org.eclipse.fennec.camel.catalog.AttributeType;
import org.eclipse.fennec.camel.catalog.Capability;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogFactory;
import org.eclipse.fennec.camel.catalog.ComponentKind;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.Repository;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.catalog.WrapInstruction;
import org.eclipse.fennec.camel.catalog.scanner.Inventory.Entry;
import org.osgi.framework.namespace.BundleNamespace;
import org.osgi.framework.namespace.HostNamespace;

import aQute.bnd.build.model.EE;
import aQute.bnd.osgi.OSInformation;
import aQute.bnd.osgi.Processor;
import aQute.bnd.osgi.resource.ResourceBuilder;

/**
 * Builds the release catalog from the release gate: the resolved bndruns of the target platform and
 * of every adapter (see the inventory task of this project). Every bundle goes into the catalog
 * repository with Maven layout; its manifest becomes capabilities and requirements, its Camel metadata
 * component twins. The companions of a component bundle are the bundles of its adapter that the base
 * does not have: the closure that resolve.adapter proved.
 */
public class CatalogScanner {

	public static final String GENERATOR = "org.eclipse.fennec.camel.catalog.scanner";

	/**
	 * A target platform: name and its native environment (osname, processor).
	 */
	public record PlatformSpec(String name, String osname, String processor) {

		/**
		 * Parses {@code name:osname=Linux,processor=aarch64}.
		 */
		public static PlatformSpec parse(String spec) {
			int colon = spec.indexOf(':');
			String name = spec.substring(0, colon);
			Map<String, String> attrs = new HashMap<>();
			for (String kv : spec.substring(colon + 1).split(",")) {
				String[] p = kv.split("=", 2);
				attrs.put(p[0].trim(), p[1].trim());
			}
			return new PlatformSpec(name, attrs.get("osname"), attrs.get("processor"));
		}
	}

	/**
	 * What to scan.
	 *
	 * @param name catalog name
	 * @param version catalog version, given per release
	 * @param camelVersion Camel version of the catalog
	 * @param inventory the bundles of the release gate
	 * @param executionEnvironment e.g. JavaSE-21
	 * @param platforms the target platforms
	 * @param repository the catalog repository with Maven layout
	 * @param output the catalog XMI file
	 * @param templates the runtime templates of the adapters ({@code <adapter project>/templates/*.json})
	 * @param generatedAt when the catalog was built, only when given (e.g. the release build's timestamp);
	 *            null keeps the catalog reproducible: the same release gives the same bytes and digest
	 */
	public record Config(String name, String version, String camelVersion, Inventory inventory, String executionEnvironment,
			List<PlatformSpec> platforms, LocalRepository repository, Path output, List<Path> templates, Date generatedAt) {

		public Config(String name, String version, String camelVersion, Inventory inventory, String executionEnvironment,
				List<PlatformSpec> platforms, LocalRepository repository, Path output, List<Path> templates) {
			this(name, version, camelVersion, inventory, executionEnvironment, platforms, repository, output, templates, null);
		}
	}

	private final CatalogFactory factory = CatalogFactory.eINSTANCE;
	private final ManifestTwin manifestTwin = new ManifestTwin();
	private final CamelMetadata camelMetadata = new CamelMetadata();
	private final PrintStream log;

	public CatalogScanner(PrintStream log) {
		this.log = log;
	}

	public Catalog scan(Config config) throws Exception {
		Inventory inventory = config.inventory();
		Catalog catalog = factory.createCatalog();
		catalog.setName(config.name());
		catalog.setVersion(config.version());
		catalog.setCamelVersion(config.camelVersion());
		if (config.generatedAt() != null) {
			catalog.setGeneratedAt(config.generatedAt());
		}
		catalog.setGenerator(GENERATOR);
		Repository repo = factory.createRepository();
		repo.setId("catalog");
		repo.setUrl(repositoryUrl(config.output(), config.repository().root()));
		catalog.getRepositories().add(repo);

		Set<String> platformKeys = new LinkedHashSet<>(inventory.coordinates(Inventory.FRAMEWORK));
		platformKeys.addAll(inventory.coordinates(Inventory.BASE));
		Map<String, Artifact> artifacts = new LinkedHashMap<>();
		Map<Artifact, List<ComponentTwin>> twins = new HashMap<>();
		for (Entry e : inventory.artifacts().values()) {
			Artifact a = artifact(e, repo, config.repository(), platformKeys.contains(e.coordinates().toString()));
			artifacts.put(e.coordinates().toString(), a);
			catalog.getArtifacts().add(a);
			List<ComponentTwin> t = camelMetadata.read(config.repository().path(e.coordinates()), a);
			twins.put(a, t);
			catalog.getComponents().addAll(t);
		}

		// runtime templates: curated and tested with the adapter, put on the twin of their component
		for (Path file : config.templates()) {
			String project = file.toAbsolutePath().getParent().getParent().getFileName().toString();
			String adapter = project.substring(project.lastIndexOf('.') + 1);
			TemplateReader.Template template = TemplateReader.read(file, adapter);
			ComponentTwin twin = catalog.getComponents().stream()
					.filter(c -> c.getKind() == ComponentKind.COMPONENT && template.component().equals(c.getName()))
					.findFirst().orElseThrow(() -> new IllegalStateException(
							file + ": no component " + template.component() + " in the catalog"));
			twin.getTemplates().add(template.template());
		}

		// companions: what resolve.adapter proved the component bundle needs beyond the base
		for (Map.Entry<String, List<Entry>> adapter : inventory.adapters().entrySet()) {
			List<Artifact> members = adapter.getValue().stream()
					.map(e -> e.coordinates().toString())
					.filter(k -> !platformKeys.contains(k))
					.map(artifacts::get)
					.toList();
			// owners: the bundles the adapter requires by identity that carry Camel components; a
			// component bundle pulled in as a dependency (camel-file for ftp) is no owner
			List<Artifact> owners = adapter.getValue().stream()
					.filter(Entry::root)
					.map(e -> artifacts.get(e.coordinates().toString()))
					.filter(a -> !twins.get(a).isEmpty())
					.toList();
			if (owners.isEmpty()) {
				log.println("WARNING: adapter " + adapter.getKey() + " brings no Camel component beyond the base");
			}
			for (Artifact owner : owners) {
				for (Artifact companion : members) {
					if (companion != owner && !owner.getCompanions().contains(companion)) {
						owner.getCompanions().add(companion);
					}
				}
			}
		}

		Entry framework = inventory.role(Inventory.FRAMEWORK).get(0);
		for (PlatformSpec spec : config.platforms()) {
			TargetPlatform platform = platform(spec, config, artifacts.get(framework.coordinates().toString()),
					config.repository().path(framework.coordinates()));
			for (String key : inventory.coordinates(Inventory.BASE)) {
				platform.getBaseFeature().add(artifacts.get(key));
			}
			catalog.getPlatforms().add(platform);
		}
		return catalog;
	}

	private Artifact artifact(Entry e, Repository repo, LocalRepository local, boolean platform) throws Exception {
		MavenCoordinates c = e.coordinates();
		Path file = local.install(e.file(), c);
		Artifact a = factory.createArtifact();
		a.setGroupId(c.groupId());
		a.setArtifactId(c.artifactId());
		a.setVersion(c.version());
		a.setClassifier(c.classifier());
		a.setType(c.type());
		a.setLocation(c.repositoryPath());
		a.setRepository(repo);
		a.setDigestAlgorithm("SHA-256");
		a.setDigest(LocalRepository.sha256(file));
		if (platform) {
			a.setOrigin(ArtifactOrigin.PLATFORM);
		} else if (isWorkspaceBundle(e)) {
			// a wrap built in this workspace: the bnd project of the same name holds the instructions
			a.setOrigin(ArtifactOrigin.WRAPPED);
			WrapInstruction wrap = factory.createWrapInstruction();
			wrap.setSource("bnd project " + e.bsn());
			a.setWrap(wrap);
		} else {
			a.setOrigin(ArtifactOrigin.BUNDLE);
		}
		if (!manifestTwin.fill(a, file)) {
			log.println("WARNING: " + c + " is no bundle");
		}
		return a;
	}

	static boolean isWorkspaceBundle(Entry e) {
		// not from a Maven layout: the local Maven repository or cnf/local (bundles published nowhere yet)
		String file = e.file().toString().replace('\\', '/');
		return !file.contains("/.m2/repository/") && !file.contains("/cnf/local/");
	}

	/**
	 * A target platform: the framework's capabilities (with the {@code system.bundle} alias), the
	 * packages and {@code osgi.ee} of the execution environment, as bnd computes them for -runee, and
	 * the {@code osgi.native} capability of the target, with bnd's processor aliases.
	 */
	private TargetPlatform platform(PlatformSpec spec, Config config, Artifact framework, Path frameworkFile)
			throws Exception {
		TargetPlatform platform = factory.createTargetPlatform();
		platform.setName(spec.name());
		platform.setFramework(framework.getGroupId() + ":" + framework.getArtifactId() + ":" + framework.getVersion());
		platform.setExecutionEnvironment(config.executionEnvironment());

		EE ee = EE.parse(config.executionEnvironment());
		if (ee == null) {
			throw new IllegalArgumentException("Unknown execution environment " + config.executionEnvironment());
		}
		manifestTwin.copyCapabilities(ee.getResource(), platform.getSystemCapabilities());

		var fwResource = ResourceBuilder.parse(frameworkFile.toFile(), frameworkFile.toUri());
		List<Capability> fwCaps = new ArrayList<>();
		manifestTwin.copyCapabilities(fwResource, fwCaps);
		for (Capability c : fwCaps) {
			if (BundleNamespace.BUNDLE_NAMESPACE.equals(c.getNamespace())
					|| HostNamespace.HOST_NAMESPACE.equals(c.getNamespace())) {
				addSystemBundleAlias(c);
			}
		}
		platform.getSystemCapabilities().addAll(fwCaps);

		try (Processor reporter = new Processor()) {
			var nativeCap = OSInformation.getNativeCapability(reporter, "native_capability",
					"osname=" + spec.osname(), "osversion=0.0.0", "processor=" + spec.processor());
			Capability c = factory.createCapability();
			c.setNamespace(nativeCap.getNamespace());
			nativeCap.getAttributes().forEach((k, v) -> c.getAttributes().add(manifestTwin.attribute(k, v)));
			platform.getSystemCapabilities().add(c);
		}
		return platform;
	}

	private void addSystemBundleAlias(Capability c) {
		for (Attribute a : c.getAttributes()) {
			if (a.getName().equals(c.getNamespace())) {
				if (a.getType() == AttributeType.STRING) {
					a.getValues().add(a.getValue());
					a.setValue(null);
					a.setType(AttributeType.LIST_STRING);
				}
				if (!a.getValues().contains("system.bundle")) {
					a.getValues().add("system.bundle");
				}
			}
		}
	}

	/**
	 * Saves the catalog as XMI.
	 */
	public static void save(Catalog catalog, Path file) throws Exception {
		Files.createDirectories(file.toAbsolutePath().getParent());
		Resource resource = new XMIResourceImpl(URI.createFileURI(file.toAbsolutePath().toString()));
		resource.getContents().add(catalog);
		resource.save(Map.of(XMLResource.OPTION_ENCODING, "UTF-8"));
	}

	/**
	 * The URL of the repository relative to the catalog file (e.g. {@code ../repository/}): no path of
	 * the build machine in the catalog. Consumers resolve it against the catalog's location, or bind the
	 * repository by its id and find the artifacts by coordinates and digest.
	 */
	static String repositoryUrl(Path catalogFile, Path repositoryRoot) {
		Path relative = catalogFile.toAbsolutePath().getParent().relativize(repositoryRoot.toAbsolutePath());
		String url = relative.toString().replace(File.separatorChar, '/');
		return url.isEmpty() ? "./" : url.endsWith("/") ? url : url + "/";
	}

	/**
	 * Arguments: {@code --inventory <file> --repo <dir> --out <file> --catalog-version <v> [--name <name>]
	 * [--camel-version <v>] [--ee <ee>] [--platform <name:osname=..,processor=..>]... [--template <file>]...
	 * [--executor-feature <file>] [--executor-atlas-feature <file>] [--executor-ddsr-feature <file>] [--generated-at <ISO-8601 instant>]}
	 */
	public static void main(String[] args) throws Exception {
		Map<String, List<String>> opts = new HashMap<>();
		for (int i = 0; i + 1 < args.length; i += 2) {
			opts.computeIfAbsent(args[i], k -> new ArrayList<>()).add(args[i + 1]);
		}
		Config config = new Config(
				one(opts, "--name", "camel"),
				one(opts, "--catalog-version", null),
				one(opts, "--camel-version", "4.18.4"),
				Inventory.read(Path.of(one(opts, "--inventory", null))),
				one(opts, "--ee", "JavaSE-21"),
				opts.getOrDefault("--platform", List.of("linux-x86_64:osname=Linux,processor=x86-64")).stream()
						.map(PlatformSpec::parse).toList(),
				new LocalRepository(Path.of(one(opts, "--repo", null))),
				Path.of(one(opts, "--out", null)),
				opts.getOrDefault("--template", List.of()).stream().map(Path::of).toList(),
				opts.containsKey("--generated-at") ? Date.from(Instant.parse(one(opts, "--generated-at", null))) : null);
		long start = System.currentTimeMillis();
		Catalog catalog = new CatalogScanner(System.out).scan(config);
		save(catalog, config.output());
		List<String> executorFeature = opts.get("--executor-feature");
		if (executorFeature != null) {
			Path file = Path.of(executorFeature.get(0));
			int bundles = ExecutorBase.write(config.inventory(), config.repository(), config.version(), file);
			System.out.printf("Executor base feature: %d bundles -> %s%n", bundles, file);
		}
		List<String> executorAtlasFeature = opts.get("--executor-atlas-feature");
		if (executorAtlasFeature != null) {
			Path file = Path.of(executorAtlasFeature.get(0));
			int bundles = ExecutorBase.write(config.inventory(), config.repository(), config.version(), file,
					ExecutorBase.Variant.ATLAS);
			System.out.printf("Executor base feature with the Model Atlas client: %d bundles -> %s%n", bundles, file);
		}
		List<String> executorDdsrFeature = opts.get("--executor-ddsr-feature");
		if (executorDdsrFeature != null) {
			Path file = Path.of(executorDdsrFeature.get(0));
			int bundles = ExecutorBase.write(config.inventory(), config.repository(), config.version(), file,
					ExecutorBase.Variant.DDSR);
			System.out.printf("Executor base feature serving CamelFlow: %d bundles -> %s%n", bundles, file);
		}
		Map<ArtifactOrigin, Integer> origins = new LinkedHashMap<>();
		catalog.getArtifacts().forEach(a -> origins.merge(a.getOrigin(), 1, Integer::sum));
		Map<ComponentKind, Integer> kinds = new LinkedHashMap<>();
		catalog.getComponents().forEach(c -> kinds.merge(c.getKind(), 1, Integer::sum));
		System.out.printf("Catalog %s %s: %d artifacts %s, %d twins %s, %d platforms, base feature %d artifacts, %d ms -> %s%n",
				catalog.getName(), catalog.getVersion(), catalog.getArtifacts().size(), origins, catalog.getComponents().size(), kinds,
				catalog.getPlatforms().size(), catalog.getPlatforms().get(0).getBaseFeature().size(),
				System.currentTimeMillis() - start, config.output());
		for (Artifact a : catalog.getArtifacts()) {
			if (!a.getCompanions().isEmpty()) {
				System.out.printf("  %s -> %s%n", a.getBsn(),
						a.getCompanions().stream().map(Artifact::getBsn).toList());
			}
		}
	}

	private static String one(Map<String, List<String>> opts, String key, String defaultValue) {
		List<String> v = opts.get(key);
		if (v == null || v.isEmpty()) {
			if (defaultValue == null) {
				throw new IllegalArgumentException("Missing " + key);
			}
			return defaultValue;
		}
		return v.get(v.size() - 1);
	}
}
