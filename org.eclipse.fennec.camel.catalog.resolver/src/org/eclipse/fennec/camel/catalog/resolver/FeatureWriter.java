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
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.TemplateVariable;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Reason;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Resolution;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Resolved;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;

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
		return feature(resolution, catalogDigest, flowXmi, null);
	}

	/**
	 * The resolution as feature JSON that carries its flow and the configurations of the runtime
	 * templates the flow needs (see {@link RuntimeTemplates}): their variables become variables of the
	 * feature (without default: the launcher must set them), the secrets and the templates used are
	 * listed in the extension {@code fennec-runtime}.
	 *
	 * @param catalogDigest SHA-256 of the catalog file resolved against, or null
	 * @param flowXmi the flow as XMI text, or null
	 * @param templates the applied templates of the flow, or null
	 */
	public static String feature(Resolution resolution, String catalogDigest, String flowXmi, RuntimeTemplates.Applied templates) {
		Map<String, String> flows = flowXmi == null ? Map.of() : Map.of(resolution.request().name(), flowXmi);
		return feature(resolution, new Content(featureId(resolution), "Flow " + resolution.request().name(), catalogDigest,
				flows, templates, false));
	}

	/**
	 * What a feature carries beside the bundles of a resolution.
	 *
	 * @param id the feature id, e.g. {@code org.iwoms.flow:<executor-id>:<n>}
	 * @param name the feature name
	 * @param catalogDigest SHA-256 of the catalog file resolved against, or null
	 * @param flows flow id to flow XMI ({@code FlowXmi.toFeatureXmi}), in
	 *            order; each becomes the configuration {@value #EXECUTOR_PID}~flow-id
	 * @param templates the applied templates of all flows, or null
	 * @param withoutPlatform leave out the bundles of the platform base: a feature on top of the base
	 *            feature the launcher started (not complete, no launch-framework extension)
	 */
	public record Content(String id, String name, String catalogDigest, Map<String, String> flows,
			RuntimeTemplates.Applied templates, boolean withoutPlatform) {

		public Content {
			Objects.requireNonNull(id, "id");
			name = name == null ? id : name;
			flows = flows == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(flows));
		}

		/**
		 * The feature of an executor: all its flows and their templates, on top of the base feature.
		 */
		public static Content executor(String id, String catalogDigest, Map<String, String> flows,
				RuntimeTemplates.Applied templates) {
			return new Content(id, "Flow executor " + id, catalogDigest, flows, templates, true);
		}
	}

	/**
	 * A resolution as feature JSON with the given id, flows and runtime templates (see {@link Content}).
	 * For an executor: a resolution of the request over all its flows ({@code Request.of(catalog, platform,
	 * id, version, flows)}) and the templates of all flows ({@code RuntimeTemplates.of(catalog, flows)}).
	 */
	public static String feature(Resolution resolution, Content content) {
		String catalogDigest = content.catalogDigest();
		RuntimeTemplates.Applied templates = content.templates();
		if (templates != null && !templates.isApplied()) {
			throw new IllegalArgumentException("Templates not applied: " + templates.failure());
		}
		boolean withTemplates = templates != null && !templates.isEmpty();
		Catalog catalog = resolution.request().catalog();
		if (!resolution.isResolved()) {
			throw new IllegalArgumentException("Not resolved: " + resolution.failure());
		}
		StringBuilder sb = new StringBuilder();
		sb.append("{\n");
		sb.append("\t\"feature-resource-version\": \"1.0\",\n");
		sb.append("\t\"id\": ").append(string(content.id())).append(",\n");
		sb.append("\t\"name\": ").append(string(content.name())).append(",\n");
		sb.append("\t\"description\": ").append(string("Resolved from catalog " + resolution.request().catalog().getName()
				+ " for target platform " + resolution.request().platform().getName())).append(",\n");
		sb.append("\t\"complete\": ").append(!content.withoutPlatform()).append(",\n");
		if (withTemplates && !templates.variables().isEmpty()) {
			sb.append("\t\"variables\": {\n");
			List<TemplateVariable> variables = new ArrayList<>(templates.variables().values());
			for (int i = 0; i < variables.size(); i++) {
				TemplateVariable v = variables.get(i);
				sb.append("\t\t").append(string(v.getName())).append(": ")
						.append(v.getDefaultValue() == null ? "null" : string(v.getDefaultValue()))
						.append(i + 1 < variables.size() ? "," : "").append("\n");
			}
			sb.append("\t},\n");
		}
		sb.append("\t\"bundles\": [\n");
		List<Resolved> bundles = ordered(resolution).stream()
				.filter(r -> !content.withoutPlatform() || r.reason() != Reason.PLATFORM).toList();
		for (int i = 0; i < bundles.size(); i++) {
			Resolved r = bundles.get(i);
			sb.append("\t\t{\n");
			sb.append("\t\t\t\"id\": ").append(string(id(r.artifact()))).append(",\n");
			sb.append("\t\t\t\"sha256\": ").append(string(r.artifact().getDigest())).append(",\n");
			sb.append("\t\t\t\"fennec.reason\": ").append(string(r.reason().name().toLowerCase(Locale.ROOT))).append("\n");
			sb.append("\t\t}").append(i + 1 < bundles.size() ? "," : "").append("\n");
		}
		sb.append("\t],\n");
		List<String> configurations = new ArrayList<>();
		content.flows().forEach((flowId, flowXmi) -> configurations.add("\t\t" + string(EXECUTOR_PID + "~" + flowId)
				+ ": {\n" + "\t\t\t\"flow\": " + string(flowXmi) + "\n\t\t}"));
		if (withTemplates) {
			templates.configurations().forEach((pid, properties) -> configurations.add("\t\t" + string(pid) + ": " + properties));
		}
		if (!configurations.isEmpty()) {
			sb.append("\t\"configurations\": {\n");
			sb.append(String.join(",\n", configurations)).append("\n");
			sb.append("\t},\n");
		}
		sb.append("\t\"extensions\": {\n");
		if (!content.withoutPlatform()) {
			sb.append("\t\t\"launch-framework\": {\n");
			sb.append("\t\t\t\"kind\": \"mandatory\",\n");
			sb.append("\t\t\t\"type\": \"artifacts\",\n");
			sb.append("\t\t\t\"artifacts\": [\n");
			sb.append("\t\t\t\t{\n\t\t\t\t\t\"id\": ").append(string(resolution.request().platform().getFramework()))
					.append("\n\t\t\t\t}\n");
			sb.append("\t\t\t]\n");
			sb.append("\t\t},\n");
		}
		sb.append("\t\t\"fennec-catalog\": {\n");
		sb.append("\t\t\t\"kind\": \"optional\",\n");
		sb.append("\t\t\t\"type\": \"json\",\n");
		sb.append("\t\t\t\"json\": {\n");
		sb.append("\t\t\t\t\"name\": ").append(string(catalog.getName())).append(",\n");
		sb.append("\t\t\t\t\"version\": ").append(string(String.valueOf(catalog.getVersion()))).append(",\n");
		sb.append("\t\t\t\t\"camelVersion\": ").append(string(catalog.getCamelVersion())).append(",\n");
		sb.append("\t\t\t\t\"platform\": ").append(string(resolution.request().platform().getName()));
		if (content.withoutPlatform()) {
			sb.append(",\n\t\t\t\t\"base\": \"excluded: the bundles of the platform base come from the base feature\"");
		}
		if (catalogDigest != null) {
			sb.append(",\n\t\t\t\t\"sha256\": ").append(string(catalogDigest));
		}
		sb.append("\n\t\t\t}\n");
		sb.append("\t\t},\n");
		if (withTemplates) {
			sb.append("\t\t\"fennec-runtime\": {\n");
			sb.append("\t\t\t\"kind\": \"optional\",\n");
			sb.append("\t\t\t\"type\": \"json\",\n");
			sb.append("\t\t\t\"json\": {\n");
			sb.append("\t\t\t\t\"templates\": [");
			sb.append(String.join(", ", templates.uses().stream().map(u -> "{\"component\": " + string(u.component())
					+ ", \"path\": " + string(u.path()) + ", \"backend\": " + string(u.template().getName())
					+ ", \"adapter\": " + string(String.valueOf(u.template().getAdapter())) + "}").toList()));
			sb.append("],\n");
			sb.append("\t\t\t\t\"variables\": ").append(described(templates.variables().values())).append(",\n");
			sb.append("\t\t\t\t\"secrets\": ").append(described(templates.secrets().values())).append("\n");
			sb.append("\t\t\t}\n");
			sb.append("\t\t},\n");
		}
		sb.append("\t\t\"fennec-merge\": {\n");
		sb.append("\t\t\t\"kind\": \"optional\",\n");
		sb.append("\t\t\t\"type\": \"text\",\n");
		sb.append("\t\t\t\"text\": [\n");
		sb.append("\t\t\t\t\"bundles: fail on conflict (same group and artifact id, other version); ")
				.append(content.withoutPlatform()
						? "the feature was resolved together with the base feature, which must be installed"
						: "the feature is complete and resolved as a whole")
				.append("\",\n");
		sb.append("\t\t\t\t\"configurations: replace existing properties\"\n");
		sb.append("\t\t\t]\n");
		sb.append("\t\t}\n");
		sb.append("\t}\n");
		sb.append("}\n");
		return sb.toString();
	}

	private static String described(Collection<TemplateVariable> variables) {
		return "[" + String.join(", ", variables.stream().map(v -> "{\"name\": " + string(v.getName())
				+ ", \"description\": " + string(String.valueOf(v.getDescription())) + "}").toList()) + "]";
	}

	/**
	 * A readable report: per artifact its reason and what pulled it in, plus count and size.
	 */
	public static String report(Resolution resolution) throws IOException {
		StringBuilder sb = new StringBuilder();
		Catalog catalog = resolution.request().catalog();
		sb.append("Flow ").append(resolution.request().name()).append(' ').append(resolution.request().version())
				.append(" against catalog ").append(catalog.getName()).append(' ').append(catalog.getVersion()).append(" on ").append(resolution.request().platform().getName())
				.append(resolution.request().resolveOptional() ? "" : " (without optional dependencies)")
				.append(resolution.request().runtimeModels() ? " (models provided by the runtime)" : "").append('\n');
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
		for (FunctionalRequirement e : resolution.external()) {
			sb.append(String.format("  %-12s %-55s %11s%n", "EXTERNAL", e.namespace() + " " + e.name(), "runtime"));
			sb.append("               <- ").append(e.usage()).append('\n');
		}
		sb.append(String.format("  %d bundles, %.1f MB (%d beyond the platform, %.1f MB)%n", resolution.artifacts().size(),
				totalSize(resolution, false) / 1048576.0,
				resolution.artifacts().stream().filter(r -> r.reason() != Reason.PLATFORM).count(),
				totalSize(resolution, true) / 1048576.0));
		return sb.toString();
	}

	/**
	 * The readable report plus the runtime templates the flow needs, with their variables and secrets.
	 */
	public static String report(Resolution resolution, RuntimeTemplates.Applied templates) throws IOException {
		StringBuilder sb = new StringBuilder(report(resolution));
		if (templates != null && !templates.isApplied()) {
			sb.append("TEMPLATES NOT APPLIED: ").append(templates.failure()).append('\n');
		} else if (templates != null && !templates.isEmpty()) {
			for (RuntimeTemplates.Use u : templates.uses()) {
				sb.append(String.format("  template %s:%s on %s (adapter %s)%n", u.component(), u.path(), u.template().getName(),
						u.template().getAdapter()));
			}
			sb.append("  configurations: ").append(String.join(", ", templates.configurations().keySet())).append('\n');
			templates.variables().values().forEach(v -> sb.append(String.format("  variable %-14s %s%s%n", v.getName(),
					v.getDescription(), v.getDefaultValue() == null ? " (required)" : " (default " + v.getDefaultValue() + ")")));
			templates.secrets().values().forEach(v -> sb.append(String.format("  secret   %-14s %s%n", v.getName(), v.getDescription())));
		}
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
		String url = a.getRepository() != null ? a.getRepository().getUrl() : catalog.getRepositories().get(0).getUrl();
		return Files.size(Path.of(repositoryUri(catalog, url)).resolve(a.getLocation()));
	}

	/**
	 * The repository URL as an absolute URI: a relative one (what the scanner writes, e.g.
	 * {@code ../repository/}) resolved against the location the catalog was loaded from.
	 */
	static URI repositoryUri(Catalog catalog, String url) {
		URI uri = URI.create(url);
		if (uri.isAbsolute()) {
			return uri;
		}
		if (catalog.eResource() == null || catalog.eResource().getURI() == null) {
			throw new IllegalStateException("The catalog " + catalog.getName() + " names its repository relatively ("
					+ url + ") but was not loaded from a location to resolve it against");
		}
		return URI.create(catalog.eResource().getURI().toString()).resolve(uri);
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
