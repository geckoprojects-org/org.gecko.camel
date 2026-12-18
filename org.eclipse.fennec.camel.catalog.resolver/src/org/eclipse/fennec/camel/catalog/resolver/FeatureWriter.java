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
package org.eclipse.fennec.camel.catalog.resolver;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Reason;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Resolution;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Resolved;

/**
 * Writes a resolution as an OSGi feature (Feature Service, JSON) and as a readable report.
 * <p>
 * The feature is named after the flow and its version ({@value #FLOW_GROUP_ID}:id:version). It lists
 * every bundle with its Maven id, its SHA-256 and the reason it is there (bundle metadata), the
 * framework in the {@code launch-framework} extension, and the catalog it was resolved against in the
 * {@code fennec-catalog} extension: the same flow version can resolve differently against another
 * catalog. Every bundle, the optional ones
 * included, is installed with the feature, so that optional imports are wired at the first resolve.
 * The feature format has no place for a merge strategy (spec gap S9: the strategy belongs to the
 * runtime API and its default is unspecified); the intended strategy is recorded in the informative
 * extension {@code fennec-merge} and must be set by the launcher.
 */
public final class FeatureWriter {

	/** The factory PID of the flow executor of the platform. */
	public static final String EXECUTOR_PID = "org.eclipse.fennec.camel.flow.executor";

	/** The group id of flow features. */
	public static final String FLOW_GROUP_ID = "org.geckoprojects.camel.flow";

	private FeatureWriter() {
	}

	/**
	 * The feature id of a flow: {@value #FLOW_GROUP_ID}:id:version.
	 */
	public static String featureId(Resolution resolution) {
		return FLOW_GROUP_ID + ":" + resolution.request().name() + ":" + resolution.request().version();
	}

	/**
	 * The feature id of an artifact: {@code groupId:artifactId[:type[:classifier]]:version}.
	 */
	public static String id(Artifact a) {
		String type = a.getType() == null ? "jar" : a.getType();
		if (a.getClassifier() != null) {
			return a.getGroupId() + ":" + a.getArtifactId() + ":" + type + ":" + a.getClassifier() + ":" + a.getVersion();
		}
		return a.getGroupId() + ":" + a.getArtifactId() + ":" + a.getVersion();
	}

	/**
	 * The resolution as feature JSON.
	 *
	 * @param catalogDigest SHA-256 of the catalog file resolved against, or null
	 */
	public static String feature(Resolution resolution, String catalogDigest) {
		return feature(resolution, catalogDigest, null);
	}

	/**
	 * The resolution as feature JSON that carries its flow: the flow (XMI) becomes the factory
	 * configuration {@value #EXECUTOR_PID}~flow-id, which the executor of the platform runs.
	 *
	 * @param catalogDigest SHA-256 of the catalog file resolved against, or null
	 * @param flowXmi the flow as XMI text, or null for a feature without configuration
	 */
	public static String feature(Resolution resolution, String catalogDigest, String flowXmi) {
		Catalog catalog = resolution.request().catalog();
		if (!resolution.isResolved()) {
			throw new IllegalArgumentException("Not resolved: " + resolution.failure());
		}
		StringBuilder sb = new StringBuilder();
		sb.append("{\n");
		sb.append("\t\"feature-resource-version\": \"1.0\",\n");
		sb.append("\t\"id\": ").append(string(featureId(resolution))).append(",\n");
		sb.append("\t\"name\": ").append(string("Flow " + resolution.request().name())).append(",\n");
		sb.append("\t\"description\": ").append(string("Resolved from catalog " + resolution.request().catalog().getName()
				+ " for target platform " + resolution.request().platform().getName())).append(",\n");
		sb.append("\t\"complete\": true,\n");
		sb.append("\t\"bundles\": [\n");
		List<Resolved> bundles = ordered(resolution);
		for (int i = 0; i < bundles.size(); i++) {
			Resolved r = bundles.get(i);
			sb.append("\t\t{\n");
			sb.append("\t\t\t\"id\": ").append(string(id(r.artifact()))).append(",\n");
			sb.append("\t\t\t\"sha256\": ").append(string(r.artifact().getDigest())).append(",\n");
			sb.append("\t\t\t\"fennec.reason\": ").append(string(r.reason().name().toLowerCase(Locale.ROOT))).append("\n");
			sb.append("\t\t}").append(i + 1 < bundles.size() ? "," : "").append("\n");
		}
		sb.append("\t],\n");
		if (flowXmi != null) {
			sb.append("\t\"configurations\": {\n");
			sb.append("\t\t").append(string(EXECUTOR_PID + "~" + resolution.request().name())).append(": {\n");
			sb.append("\t\t\t\"flow\": ").append(string(flowXmi)).append("\n");
			sb.append("\t\t}\n");
			sb.append("\t},\n");
		}
		sb.append("\t\"extensions\": {\n");
		sb.append("\t\t\"launch-framework\": {\n");
		sb.append("\t\t\t\"kind\": \"mandatory\",\n");
		sb.append("\t\t\t\"type\": \"artifacts\",\n");
		sb.append("\t\t\t\"artifacts\": [\n");
		sb.append("\t\t\t\t{\n\t\t\t\t\t\"id\": ").append(string(resolution.request().platform().getFramework()))
				.append("\n\t\t\t\t}\n");
		sb.append("\t\t\t]\n");
		sb.append("\t\t},\n");
		sb.append("\t\t\"fennec-catalog\": {\n");
		sb.append("\t\t\t\"kind\": \"optional\",\n");
		sb.append("\t\t\t\"type\": \"json\",\n");
		sb.append("\t\t\t\"json\": {\n");
		sb.append("\t\t\t\t\"name\": ").append(string(catalog.getName())).append(",\n");
		sb.append("\t\t\t\t\"version\": ").append(string(String.valueOf(catalog.getVersion()))).append(",\n");
		sb.append("\t\t\t\t\"camelVersion\": ").append(string(catalog.getCamelVersion())).append(",\n");
		sb.append("\t\t\t\t\"platform\": ").append(string(resolution.request().platform().getName()));
		if (catalogDigest != null) {
			sb.append(",\n\t\t\t\t\"sha256\": ").append(string(catalogDigest));
		}
		sb.append("\n\t\t\t}\n");
		sb.append("\t\t},\n");
		sb.append("\t\t\"fennec-merge\": {\n");
		sb.append("\t\t\t\"kind\": \"optional\",\n");
		sb.append("\t\t\t\"type\": \"text\",\n");
		sb.append("\t\t\t\"text\": [\n");
		sb.append("\t\t\t\t\"bundles: fail on conflict (same group and artifact id, other version); the feature is complete and resolved as a whole\",\n");
		sb.append("\t\t\t\t\"configurations: replace existing properties\"\n");
		sb.append("\t\t\t]\n");
		sb.append("\t\t}\n");
		sb.append("\t}\n");
		sb.append("}\n");
		return sb.toString();
	}

	/**
	 * A readable report: per artifact its reason and what pulled it in, plus count and size.
	 */
	public static String report(Resolution resolution) throws IOException {
		StringBuilder sb = new StringBuilder();
		Catalog catalog = resolution.request().catalog();
		sb.append("Flow ").append(resolution.request().name()).append(' ').append(resolution.request().version())
				.append(" against catalog ").append(catalog.getName()).append(' ').append(catalog.getVersion()).append(" on ").append(resolution.request().platform().getName())
				.append(resolution.request().resolveOptional() ? "" : " (without optional dependencies)").append('\n');
		if (!resolution.isResolved()) {
			sb.append("NOT RESOLVED: ").append(resolution.failure()).append('\n');
			return sb.toString();
		}
		for (Resolved r : ordered(resolution)) {
			sb.append(String.format("  %-12s %-55s %8.1f KB", r.reason(), r.artifact().getBsn() + " " + r.artifact().getBundleVersion(),
					size(catalog, r.artifact()) / 1024.0));
			if (r.reason() == Reason.OPTIONAL) {
				String adapters = catalog.getArtifacts().stream()
						.filter(o -> o.getCompanions().contains(r.artifact()))
						.map(Artifact::getBsn).collect(Collectors.joining(", "));
				sb.append(adapters.isEmpty() ? "" : "  provider from the adapter of " + adapters);
			}
			sb.append('\n');
			if (r.reason() != Reason.PLATFORM) {
				r.because().stream().distinct().limit(3).forEach(b -> sb.append("               <- ").append(b).append('\n'));
			}
		}
		sb.append(String.format("  %d bundles, %.1f MB (%d beyond the platform, %.1f MB)%n", resolution.artifacts().size(),
				totalSize(resolution, false) / 1048576.0,
				resolution.artifacts().stream().filter(r -> r.reason() != Reason.PLATFORM).count(),
				totalSize(resolution, true) / 1048576.0));
		return sb.toString();
	}

	/**
	 * Total size of the resolved artifacts in bytes.
	 *
	 * @param beyondPlatform only the artifacts that are not part of the platform base
	 */
	public static long totalSize(Resolution resolution, boolean beyondPlatform) throws IOException {
		long total = 0;
		for (Resolved r : resolution.artifacts()) {
			if (!beyondPlatform || r.reason() != Reason.PLATFORM) {
				total += size(resolution.request().catalog(), r.artifact());
			}
		}
		return total;
	}

	private static long size(Catalog catalog, Artifact a) throws IOException {
		Path root = Path.of(URI.create(a.getRepository() != null ? a.getRepository().getUrl()
				: catalog.getRepositories().get(0).getUrl()));
		return Files.size(root.resolve(a.getLocation()));
	}

	private static List<Resolved> ordered(Resolution resolution) {
		List<Resolved> result = new ArrayList<>(resolution.artifacts());
		result.sort(Comparator.comparing(Resolved::reason).thenComparing(r -> r.artifact().getBsn()));
		return result;
	}

	private static String string(String s) {
		StringBuilder sb = new StringBuilder("\"");
		for (char c : s.toCharArray()) {
			switch (c) {
			case '"' -> sb.append("\\\"");
			case '\\' -> sb.append("\\\\");
			case '\n' -> sb.append("\\n");
			case '\t' -> sb.append("\\t");
			default -> {
				if (c < 0x20) {
					sb.append(String.format("\\u%04x", (int) c));
				} else {
					sb.append(c);
				}
			}
			}
		}
		return sb.append('"').toString();
	}
}
