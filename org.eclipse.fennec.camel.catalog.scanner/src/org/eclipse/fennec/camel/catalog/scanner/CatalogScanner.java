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

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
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
import org.eclipse.fennec.camel.catalog.Entry;
import org.eclipse.fennec.camel.catalog.Repository;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.catalog.WrapInstruction;
import org.eclipse.fennec.camel.catalog.scanner.KarafFeatures.BundleRef;
import org.osgi.framework.namespace.BundleNamespace;
import org.osgi.framework.namespace.HostNamespace;

import aQute.bnd.build.model.EE;
import aQute.bnd.osgi.resource.ResourceBuilder;

/**
 * Builds a catalog: expands Karaf features into their bundles, fetches them into a local repository,
 * wraps plain jars with bnd, maps every manifest onto capabilities and requirements, reads the Camel
 * metadata into component twins and describes the target platform (framework, execution environment
 * and the base feature that every flow gets anyway).
 */
public class CatalogScanner {

	public static final String GENERATOR = "org.eclipse.fennec.camel.catalog.scanner";
	private static final String WRAPPED_CLASSIFIER = "wrapped";

	/**
	 * What to scan.
	 *
	 * @param name catalog name
	 * @param camelVersion Camel version of the features file
	 * @param features the Karaf features file
	 * @param baseFeatures features of the target platform's base (their component bundles stay
	 *            components and are resolved on demand only)
	 * @param componentFeatures features whose bundles become catalog entries
	 * @param excludedFeatures features left out with everything only they bring in (e.g. spifly)
	 * @param extraBundles further bundles, as Maven URLs
	 * @param framework the OSGi framework, as Maven URL
	 * @param executionEnvironment e.g. JavaSE-21
	 * @param repository the local repository with Maven layout
	 * @param output the catalog XMI file
	 */
	public record Config(String name, String camelVersion, Path features, List<String> baseFeatures,
			List<String> componentFeatures, Set<String> excludedFeatures, List<String> extraBundles,
			String framework, String executionEnvironment, LocalRepository repository, Path output) {
	}

	private final CatalogFactory factory = CatalogFactory.eINSTANCE;
	private final ManifestTwin manifestTwin = new ManifestTwin();
	private final CamelMetadata camelMetadata = new CamelMetadata();
	private final Wrapper wrapper = new Wrapper();
	private final PrintStream log;

	public CatalogScanner(PrintStream log) {
		this.log = log;
	}

	public Catalog scan(Config config) throws Exception {
		KarafFeatures features;
		try (InputStream in = Files.newInputStream(config.features())) {
			features = KarafFeatures.parse(in);
		}
		Catalog catalog = factory.createCatalog();
		catalog.setName(config.name());
		catalog.setCamelVersion(config.camelVersion());
		catalog.setGeneratedAt(new Date());
		catalog.setGenerator(GENERATOR);
		Repository repo = factory.createRepository();
		repo.setId("local");
		repo.setUrl(config.repository().root().toUri().toString());
		catalog.getRepositories().add(repo);

		Set<String> missing = new LinkedHashSet<>();
		List<BundleRef> base = features.expand(config.baseFeatures(), config.excludedFeatures(), missing);
		List<BundleRef> all = new ArrayList<>(base);
		Set<String> seen = new LinkedHashSet<>();
		base.forEach(b -> seen.add(b.coordinates().toString()));
		for (BundleRef b : features.expand(config.componentFeatures(), config.excludedFeatures(), missing)) {
			if (seen.add(b.coordinates().toString())) {
				all.add(b);
			}
		}
		for (String url : config.extraBundles()) {
			BundleRef b = KarafFeatures.parseBundle(url);
			if (seen.add(b.coordinates().toString())) {
				all.add(b);
			}
		}
		if (!missing.isEmpty()) {
			log.println("Features not defined in " + config.features().getFileName() + " (left out): " + missing);
		}

		Set<String> baseKeys = new LinkedHashSet<>();
		base.forEach(b -> baseKeys.add(b.coordinates().toString()));
		Map<String, Artifact> artifacts = new LinkedHashMap<>();
		Map<Artifact, List<ComponentTwin>> twinsByArtifact = new HashMap<>();
		for (BundleRef ref : all) {
			Artifact a = artifact(ref, repo, config.repository());
			artifacts.put(ref.coordinates().toString(), a);
			catalog.getArtifacts().add(a);
			List<ComponentTwin> twins = camelMetadata.read(config.repository().root().resolve(a.getLocation()), a);
			twinsByArtifact.put(a, twins);
			catalog.getComponents().addAll(twins);
		}

		addCompanions(features, config, baseKeys, artifacts, twinsByArtifact);

		TargetPlatform platform = platform(config, repo, catalog);
		for (String key : baseKeys) {
			Artifact a = artifacts.get(key);
			// component bundles of the base stay catalog components: resolved only when a flow needs them
			boolean component = twinsByArtifact.get(a).stream().anyMatch(t -> t.getKind() == ComponentKind.COMPONENT);
			if (!component) {
				platform.getBaseFeature().add(a);
				if (a.getOrigin() == ArtifactOrigin.BUNDLE) {
					a.setOrigin(ArtifactOrigin.PLATFORM);
				}
			}
		}
		catalog.getPlatforms().add(platform);
		return catalog;
	}

	/**
	 * Records the Karaf feature membership: the artifacts of a component feature (without the base)
	 * become companions of the artifacts in it that carry twins. Wrapped jars import everything
	 * optionally, so only the feature says that kafka-clients needs zstd, snappy and lz4.
	 */
	private void addCompanions(KarafFeatures features, Config config, Set<String> baseKeys,
			Map<String, Artifact> artifacts, Map<Artifact, List<ComponentTwin>> twinsByArtifact) {
		for (String feature : config.componentFeatures()) {
			List<Artifact> members = features.expand(feature, config.excludedFeatures(), new LinkedHashSet<>())
					.stream()
					.map(b -> b.coordinates().toString())
					.filter(k -> !baseKeys.contains(k))
					.map(artifacts::get)
					.toList();
			for (Artifact owner : members) {
				if (twinsByArtifact.getOrDefault(owner, List.of()).isEmpty()) {
					continue;
				}
				for (Artifact companion : members) {
					if (companion != owner && !owner.getCompanions().contains(companion)) {
						owner.getCompanions().add(companion);
					}
				}
			}
		}
	}

	private Artifact artifact(BundleRef ref, Repository repo, LocalRepository local) throws Exception {
		MavenCoordinates source = ref.coordinates();
		Path sourceFile = local.fetch(source);
		Artifact a = factory.createArtifact();
		a.setRepository(repo);
		a.setDigestAlgorithm("SHA-256");
		MavenCoordinates coordinates = source;
		Path file = sourceFile;
		if (ref.isWrap()) {
			coordinates = source.withClassifier(WRAPPED_CLASSIFIER);
			file = local.path(coordinates);
			wrapper.wrap(sourceFile, file, ref.wrapInstructions());
			WrapInstruction wrap = factory.createWrapInstruction();
			wrap.setSource(source.toString());
			wrap.setOriginalDigest(LocalRepository.sha256(sourceFile));
			Wrapper.bndInstructions(ref.wrapInstructions()).forEach((k, v) -> {
				Entry e = factory.createEntry();
				e.setKey(k);
				e.setValue(v);
				wrap.getInstructions().add(e);
			});
			a.setWrap(wrap);
			a.setOrigin(ArtifactOrigin.WRAPPED);
		} else {
			a.setOrigin(ArtifactOrigin.BUNDLE);
		}
		a.setGroupId(coordinates.groupId());
		a.setArtifactId(coordinates.artifactId());
		a.setVersion(coordinates.version());
		a.setClassifier(coordinates.classifier());
		a.setType(coordinates.type());
		a.setLocation(coordinates.repositoryPath());
		a.setDigest(LocalRepository.sha256(file));
		if (!manifestTwin.fill(a, file)) {
			log.println("WARNING: " + coordinates + " is no bundle");
		}
		return a;
	}

	/**
	 * The target platform: the framework's capabilities (with the {@code system.bundle} alias) and the
	 * packages and {@code osgi.ee} of the execution environment, as bnd computes them for -runee.
	 */
	private TargetPlatform platform(Config config, Repository repo, Catalog catalog) throws Exception {
		TargetPlatform platform = factory.createTargetPlatform();
		MavenCoordinates fw = MavenCoordinates.parseMvnUrl(config.framework());
		platform.setName(fw.artifactId() + "-" + fw.version() + "_" + config.executionEnvironment());
		platform.setFramework(fw.toString());
		platform.setExecutionEnvironment(config.executionEnvironment());

		EE ee = EE.parse(config.executionEnvironment());
		if (ee == null) {
			throw new IllegalArgumentException("Unknown execution environment " + config.executionEnvironment());
		}
		manifestTwin.copyCapabilities(ee.getResource(), platform.getSystemCapabilities());

		Path fwFile = config.repository().fetch(fw);
		var fwResource = ResourceBuilder.parse(fwFile.toFile(), fwFile.toUri());
		List<Capability> fwCaps = new ArrayList<>();
		manifestTwin.copyCapabilities(fwResource, fwCaps);
		for (Capability c : fwCaps) {
			if (BundleNamespace.BUNDLE_NAMESPACE.equals(c.getNamespace())
					|| HostNamespace.HOST_NAMESPACE.equals(c.getNamespace())) {
				addSystemBundleAlias(c);
			}
		}
		platform.getSystemCapabilities().addAll(fwCaps);

		Artifact fwArtifact = factory.createArtifact();
		fwArtifact.setGroupId(fw.groupId());
		fwArtifact.setArtifactId(fw.artifactId());
		fwArtifact.setVersion(fw.version());
		fwArtifact.setType(fw.type());
		fwArtifact.setLocation(fw.repositoryPath());
		fwArtifact.setRepository(repo);
		fwArtifact.setDigestAlgorithm("SHA-256");
		fwArtifact.setDigest(LocalRepository.sha256(fwFile));
		fwArtifact.setOrigin(ArtifactOrigin.PLATFORM);
		manifestTwin.fill(fwArtifact, fwResource);
		catalog.getArtifacts().add(fwArtifact);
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
	 * Arguments: {@code --features <file> --repo <dir> [--remote <url>] [--name <name>]
	 * [--camel-version <v>] [--base <feature>]... [--feature <feature>]... [--exclude <feature>]...
	 * [--bundle <mvn-url>]... [--framework <mvn-url>] [--ee <ee>] --out <file>}
	 */
	public static void main(String[] args) throws Exception {
		Map<String, List<String>> opts = new HashMap<>();
		for (int i = 0; i + 1 < args.length; i += 2) {
			opts.computeIfAbsent(args[i], k -> new ArrayList<>()).add(args[i + 1]);
		}
		Config config = new Config(
				one(opts, "--name", "camel"),
				one(opts, "--camel-version", "4.18.4"),
				Path.of(one(opts, "--features", null)),
				opts.getOrDefault("--base", List.of("camel-core")),
				opts.getOrDefault("--feature", List.of()),
				new LinkedHashSet<>(opts.getOrDefault("--exclude", List.of("spifly"))),
				opts.getOrDefault("--bundle", List.of()),
				one(opts, "--framework", "mvn:org.apache.felix/org.apache.felix.framework/7.0.5"),
				one(opts, "--ee", "JavaSE-21"),
				new LocalRepository(Path.of(one(opts, "--repo", null)),
						one(opts, "--remote", LocalRepository.MAVEN_CENTRAL)),
				Path.of(one(opts, "--out", null)));
		long start = System.currentTimeMillis();
		Catalog catalog = new CatalogScanner(System.out).scan(config);
		save(catalog, config.output());
		Map<ArtifactOrigin, Integer> origins = new LinkedHashMap<>();
		catalog.getArtifacts().forEach(a -> origins.merge(a.getOrigin(), 1, Integer::sum));
		Map<ComponentKind, Integer> kinds = new LinkedHashMap<>();
		catalog.getComponents().forEach(c -> kinds.merge(c.getKind(), 1, Integer::sum));
		System.out.printf("Catalog %s: %d artifacts %s, %d twins %s, base feature %d artifacts, %d ms -> %s%n",
				catalog.getName(), catalog.getArtifacts().size(), origins, catalog.getComponents().size(), kinds,
				catalog.getPlatforms().get(0).getBaseFeature().size(), System.currentTimeMillis() - start,
				config.output());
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
