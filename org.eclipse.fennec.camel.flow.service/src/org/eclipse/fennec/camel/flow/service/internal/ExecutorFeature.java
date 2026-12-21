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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Request;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Resolution;
import org.eclipse.fennec.camel.catalog.resolver.FeatureWriter;
import org.eclipse.fennec.camel.catalog.resolver.RuntimeTemplates;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.service.model.DeployResult;
import org.eclipse.fennec.camel.flow.service.model.FlowServiceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.grack.nanojson.JsonObject;
import com.grack.nanojson.JsonParser;
import com.grack.nanojson.JsonParserException;

/**
 * The feature of one executor and the flows in it, kept on disk: the feature file the deployer reads,
 * and next to it a directory with every deployed flow and the generation of the feature. A deploy or
 * withdraw resolves all flows again (the models are left to the runtime) and writes the feature with a
 * new version; when it cannot be resolved nothing changes.
 * <p>
 * Plain Java, no OSGi: the catalog, the platform and the resolver are given.
 */
public final class ExecutorFeature {

	private static final Logger LOG = LoggerFactory.getLogger(ExecutorFeature.class);

	/** The group of executor features: {@code org.geckoprojects.camel.executor:<executor>:1.0.<generation>}. */
	public static final String GROUP = "org.geckoprojects.camel.executor";

	private static final String FLOW_SUFFIX = ".flow";
	private static final String GENERATION = "generation";
	private static final Pattern FLOW_ID = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]*");

	/**
	 * @param catalog the catalog of the release
	 * @param catalogDigest sha256 of the catalog file (in the feature's fennec-catalog extension)
	 * @param platform the target platform of the executor
	 * @param resolver the resolver
	 * @param executor the id of the executor (artifact of the feature id)
	 * @param featureFile the feature the deployer installs (e.g. /feature/executor.json)
	 * @param variablesFile the values of the feature's variables (e.g. /feature/variables.json), read only
	 * @param flowsDir where the deployed flows are kept (e.g. /feature/flows)
	 */
	public record Setup(Catalog catalog, String catalogDigest, TargetPlatform platform, CatalogResolver resolver,
			String executor, Path featureFile, Path variablesFile, Path flowsDir) {
	}

	private final Setup setup;
	/** id -> flow XMI as deployed, in the order of the ids */
	private final Map<String, String> flows = new TreeMap<>();
	private final Map<String, String> versions = new TreeMap<>();
	private int generation;

	public ExecutorFeature(Setup setup) throws IOException {
		this.setup = setup;
		Files.createDirectories(setup.flowsDir());
		Path generationFile = setup.flowsDir().resolve(GENERATION);
		if (Files.exists(generationFile)) {
			generation = Integer.parseInt(Files.readString(generationFile).trim());
		}
		try (Stream<Path> files = Files.list(setup.flowsDir())) {
			for (Path file : files.filter(f -> f.getFileName().toString().endsWith(FLOW_SUFFIX)).toList()) {
				String xmi = Files.readString(file, StandardCharsets.UTF_8);
				try {
					Flow flow = FlowXmi.fromXmi(xmi);
					flows.put(flow.getId(), xmi);
					versions.put(flow.getId(), flow.getVersion());
				} catch (IOException e) {
					LOG.error("Deployed flow {} cannot be read and is left out: {}", file, e.getMessage());
				}
			}
		}
		LOG.info("Executor {}: {} flows deployed, generation {}", setup.executor(), flows.keySet(), generation);
	}

	/** The catalog as {@code <name>:<version>}. */
	public String catalogVersion() {
		return setup.catalog().getName() + ":" + setup.catalog().getVersion();
	}

	/** The deployed flows: id -> version. */
	public synchronized Map<String, String> deployed() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(versions));
	}

	/** The id of the feature as it is now, or null before the first deploy. */
	public synchronized String featureId() {
		return flows.isEmpty() ? null : featureId(generation);
	}

	/**
	 * Deploys a flow (XMI) or replaces the flow with its id.
	 */
	public synchronized DeployResult deploy(String flowXmi) {
		if (flowXmi == null || flowXmi.isBlank()) {
			return rejected(List.of("No flow given"));
		}
		try {
			return deploy(FlowXmi.fromXmi(flowXmi));
		} catch (IOException | RuntimeException e) {
			return rejected(List.of("The flow cannot be read: " + e.getMessage()));
		}
	}

	/**
	 * Deploys a flow or replaces the flow with its id.
	 */
	public synchronized DeployResult deploy(Flow flow) {
		if (flow == null) {
			return rejected(List.of("No flow given"));
		}
		List<String> problems = new ArrayList<>();
		if (flow.getId() == null || !FLOW_ID.matcher(flow.getId()).matches()) {
			problems.add("The flow needs an id of letters, digits, '.', '_' and '-', got " + flow.getId());
		}
		if (flow.getVersion() == null || flow.getVersion().isBlank()) {
			problems.add("The flow " + flow.getId() + " needs a version");
		}
		if (!problems.isEmpty()) {
			return rejected(problems);
		}
		String xmi;
		try {
			xmi = FlowXmi.toXmi(flow);
		} catch (IOException | RuntimeException e) {
			return rejected(List.of("The flow cannot be written: " + e.getMessage()));
		}
		Map<String, String> next = new TreeMap<>(flows);
		next.put(flow.getId(), xmi);
		return write(next);
	}

	/**
	 * Takes a flow out of the feature; the last flow takes the feature with it.
	 */
	public synchronized DeployResult withdraw(String flowId) {
		if (flowId == null || !flows.containsKey(flowId)) {
			return rejected(List.of("The flow " + flowId + " is not deployed"));
		}
		Map<String, String> next = new TreeMap<>(flows);
		next.remove(flowId);
		return write(next);
	}

	private DeployResult write(Map<String, String> next) {
		Map<String, Flow> parsed = new LinkedHashMap<>();
		try {
			for (Map.Entry<String, String> e : next.entrySet()) {
				parsed.put(e.getKey(), FlowXmi.fromXmi(e.getValue()));
			}
		} catch (IOException e) {
			return rejected(List.of("A deployed flow cannot be read: " + e.getMessage()));
		}
		int nextGeneration = generation + 1;
		List<String> warnings = new ArrayList<>();
		try {
			if (parsed.isEmpty()) {
				Files.deleteIfExists(setup.featureFile());
			} else {
				String json = feature(parsed, nextGeneration, warnings);
				if (json == null) {
					return rejected(warnings);
				}
				Files.createDirectories(setup.featureFile().toAbsolutePath().getParent());
				writeAtomically(setup.featureFile(), json);
			}
			store(next, nextGeneration);
		} catch (IOException e) {
			return rejected(List.of("The feature cannot be written: " + e.getMessage()));
		}
		Set<String> removed = new HashSet<>(flows.keySet());
		removed.removeAll(next.keySet());
		flows.clear();
		flows.putAll(next);
		versions.clear();
		parsed.forEach((id, flow) -> versions.put(id, flow.getVersion()));
		generation = nextGeneration;
		LOG.info("Executor {}: feature {} with flows {}{}", setup.executor(),
				parsed.isEmpty() ? "removed" : featureId(generation), versions, removed.isEmpty() ? "" : ", withdrawn " + removed);
		return result(true, warnings);
	}

	/** The feature JSON, or null with the problems when the flows cannot be resolved. */
	private String feature(Map<String, Flow> flows, int nextGeneration, List<String> problems) throws IOException {
		String version = "1.0." + nextGeneration;
		Request request;
		try {
			request = Request.of(setup.catalog(), setup.platform(), setup.executor(), version, flows.values())
					.withRuntimeModels();
		} catch (IllegalArgumentException e) {
			problems.add(e.getMessage());
			return null;
		}
		Resolution resolution = setup.resolver().resolve(request);
		if (!resolution.isResolved()) {
			problems.add("The flows cannot be resolved against the catalog " + catalogVersion() + ": "
					+ resolution.failure());
			return null;
		}
		RuntimeTemplates.Applied templates = RuntimeTemplates.of(setup.catalog(), flows.values());
		if (!templates.isApplied()) {
			problems.add(templates.failure());
			return null;
		}
		Map<String, String> xmi = new LinkedHashMap<>();
		for (Flow flow : flows.values()) {
			xmi.put(flow.getId(), FlowXmi.toFeatureXmi(flow));
		}
		Set<String> values = variableValues();
		templates.variables().keySet().stream().filter(v -> !values.contains(v))
				.forEach(v -> problems.add("The variable " + v + " has no value in " + setup.variablesFile()));
		return FeatureWriter.feature(resolution,
				FeatureWriter.Content.executor(featureId(nextGeneration), setup.catalogDigest(), xmi, templates));
	}

	private Set<String> variableValues() {
		try {
			if (setup.variablesFile() == null || !Files.exists(setup.variablesFile())) {
				return Set.of();
			}
			JsonObject values = JsonParser.object().from(Files.readString(setup.variablesFile(), StandardCharsets.UTF_8));
			return values.keySet();
		} catch (IOException | JsonParserException e) {
			LOG.warn("Variables {} cannot be read: {}", setup.variablesFile(), e.getMessage());
			return Set.of();
		}
	}

	private void store(Map<String, String> next, int nextGeneration) throws IOException {
		for (Map.Entry<String, String> e : next.entrySet()) {
			writeAtomically(setup.flowsDir().resolve(e.getKey() + FLOW_SUFFIX), e.getValue());
		}
		for (String id : flows.keySet()) {
			if (!next.containsKey(id)) {
				Files.deleteIfExists(setup.flowsDir().resolve(id + FLOW_SUFFIX));
			}
		}
		writeAtomically(setup.flowsDir().resolve(GENERATION), Integer.toString(nextGeneration));
	}

	private static void writeAtomically(Path file, String content) throws IOException {
		Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
		Files.writeString(tmp, content, StandardCharsets.UTF_8);
		Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
	}

	private String featureId(int g) {
		return GROUP + ":" + setup.executor() + ":1.0." + g;
	}

	private DeployResult rejected(List<String> problems) {
		LOG.warn("Executor {}: not changed: {}", setup.executor(), problems);
		return result(false, problems);
	}

	private DeployResult result(boolean accepted, List<String> problems) {
		DeployResult result = FlowServiceFactory.eINSTANCE.createDeployResult();
		result.setAccepted(accepted);
		String id = featureId();
		if (id != null) {
			result.setFeatureId(id);
			result.setFeatureVersion("1.0." + generation);
		}
		result.getFlowIds().addAll(flows.keySet());
		result.getProblems().addAll(problems);
		return result;
	}
}
