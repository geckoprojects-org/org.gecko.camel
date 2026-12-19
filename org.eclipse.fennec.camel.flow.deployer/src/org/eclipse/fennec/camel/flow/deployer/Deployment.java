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
package org.eclipse.fennec.camel.flow.deployer;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.osgi.service.feature.ID;
import org.osgi.service.featurelauncher.repository.ArtifactRepository;
import org.osgi.service.featurelauncher.runtime.FeatureRuntime;
import org.osgi.service.featurelauncher.runtime.InstalledFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.grack.nanojson.JsonObject;
import com.grack.nanojson.JsonParser;
import com.grack.nanojson.JsonParserException;

/**
 * The feature of an executor in a running framework: installed through the {@link FeatureRuntime}
 * when its file appears, updated when the file or the variables change, removed when the file goes.
 * The framework itself was started with the base feature (platform and this deployer), which the
 * runtime does not touch.
 * <p>
 * {@link #check()} compares the files with what was deployed last; called again and again (the
 * deployer polls), it acts only on a change. A failed deployment is not repeated until the files change
 * again: the error stays in the log, the previous feature stays installed.
 * <p>
 * The variables file holds the values of the feature's variables: a JSON object, either the values
 * themselves or, like the environment of a flow, an object with a member {@code variables}.
 */
class Deployment {

	private static final Logger LOG = LoggerFactory.getLogger(Deployment.class);

	/** The name the repository of the release catalog is given in an install or update. */
	static final String REPOSITORY_NAME = "catalog";

	private final FeatureRuntime runtime;
	private final Path featureFile;
	private final Path variablesFile;
	private final Path repository;

	private String deployedDigest;
	private ID deployed;

	Deployment(FeatureRuntime runtime, Path featureFile, Path variablesFile, Path repository) {
		this.runtime = runtime;
		this.featureFile = featureFile;
		this.variablesFile = variablesFile;
		this.repository = repository;
	}

	/** The feature this deployment installed, or {@code null}. */
	ID deployed() {
		return deployed;
	}

	/** Deploys the feature file if it or the variables changed since the last call. */
	synchronized void check() {
		String feature;
		String variables;
		try {
			feature = read(featureFile);
			variables = read(variablesFile);
		} catch (IOException e) {
			LOG.warn("Executor feature: cannot read {} or {}: {}", featureFile, variablesFile, e.getMessage());
			return;
		}
		String digest = digest(feature, variables);
		if (Objects.equals(digest, deployedDigest)) {
			return;
		}
		deployedDigest = digest;
		if (feature == null) {
			remove();
			return;
		}
		try {
			deploy(feature, variables);
		} catch (RuntimeException | JsonParserException e) {
			LOG.error("Executor feature {} not deployed, {} stays: {}", featureFile,
					deployed == null ? "nothing" : deployed, e.getMessage(), e);
		}
	}

	private void deploy(String feature, String variables) throws JsonParserException {
		Map<String, Object> values = variables(variables);
		ID target = target(feature);
		ArtifactRepository catalog = runtime.createRepository(repository);
		long start = System.nanoTime();
		InstalledFeature installed;
		if (target == null) {
			installed = runtime.install(new StringReader(feature)).useDefaultRepositories(false)
					.addRepository(REPOSITORY_NAME, catalog).withVariables(values).install();
		} else {
			installed = runtime.update(target, new StringReader(feature)).useDefaultRepositories(false)
					.addRepository(REPOSITORY_NAME, catalog).withVariables(values).update();
		}
		deployed = installed.getFeature().getID();
		LOG.info("Executor feature {} {}{}: {} bundles, {} configurations, variables {} ({} ms)", deployed,
				target == null ? "installed" : "updated", target == null || target.equals(deployed) ? "" : " from " + target,
				installed.getInstalledBundles().size(), installed.getInstalledConfigurations().size(), values.keySet(),
				(System.nanoTime() - start) / 1_000_000);
	}

	private void remove() {
		if (deployed == null) {
			return;
		}
		ID removed = deployed;
		try {
			runtime.remove(removed);
			deployed = null;
			LOG.info("Executor feature {} removed: {} is gone", removed, featureFile);
		} catch (RuntimeException e) {
			LOG.error("Executor feature {} not removed: {}", removed, e.getMessage(), e);
		}
	}

	/**
	 * The installed feature the new one replaces: the one deployed before, or (after a restart of the
	 * deployer) a feature not launched with the framework that has the group and artifact of the new one.
	 */
	private ID target(String feature) throws JsonParserException {
		if (deployed != null) {
			return deployed;
		}
		String id = JsonParser.object().from(feature).getString("id");
		String[] gav = id == null ? new String[0] : id.split(":");
		if (gav.length < 3) {
			throw new IllegalArgumentException("the feature has no id group:artifact:version: " + id);
		}
		return runtime.getInstalledFeatures().stream().filter(f -> !f.isInitialLaunch())
				.map(f -> f.getFeature().getID())
				.filter(i -> i.getGroupId().equals(gav[0]) && i.getArtifactId().equals(gav[1])).findFirst()
				.orElse(null);
	}

	private static Map<String, Object> variables(String json) throws JsonParserException {
		if (json == null) {
			return Map.of();
		}
		JsonObject object = JsonParser.object().from(json);
		Object nested = object.get("variables");
		Map<String, Object> values = new LinkedHashMap<>(nested instanceof Map<?, ?> ? object.getObject("variables") : object);
		values.keySet().removeIf(k -> k.startsWith("//"));
		return values;
	}

	private static String read(Path file) throws IOException {
		try {
			return Files.readString(file, StandardCharsets.UTF_8);
		} catch (NoSuchFileException e) {
			return null;
		}
	}

	private static String digest(String feature, String variables) {
		try {
			MessageDigest sha = MessageDigest.getInstance("SHA-256");
			sha.update(String.valueOf(feature).getBytes(StandardCharsets.UTF_8));
			sha.update((byte) 0);
			sha.update(String.valueOf(variables).getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(sha.digest());
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
