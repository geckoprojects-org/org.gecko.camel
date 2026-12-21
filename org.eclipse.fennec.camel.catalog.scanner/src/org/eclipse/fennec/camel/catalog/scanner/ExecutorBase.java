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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.fennec.camel.catalog.scanner.Inventory.Entry;

/**
 * The base feature of the executor container (org.eclipse.fennec.camel.platform/executor.bndrun):
 * the platform base plus the Feature Runtime and the deployer, which install and update the
 * executor's feature in the running framework. The bundles of the runtime go into the catalog
 * repository, not into the catalog: no flow resolves against them.
 * <p>
 * The variant {@link Variant#ATLAS} (executor-atlas.bndrun) adds the Model Atlas client: the executor
 * gets its EMF models from a Model Atlas at runtime. Its feature carries the variable {@value #ATLAS_URL}
 * and the configuration of the client ({@value #ATLAS_PID}).
 * <p>
 * The variant {@link Variant#DDSR} (executor-ddsr.bndrun) serves the DDSR service CamelFlow
 * ({@value #FLOW_SERVICE_PID}): deploy, withdraw and the state of the flows, exported through the Remote
 * Service Admin of Eclipse Fennec Services ({@value #RSA_PROVIDER_PID}) and announced to the broker
 * {@value #DDSR_URL}.
 */
public final class ExecutorBase {

	/** The factory PID of the OSGi Model Atlas client. */
	public static final String ATLAS_PID = "org.eclipse.fennec.model.atlas.rest.client";
	/** The feature variable with the base URI of the Atlas REST API, filled by the portal. */
	public static final String ATLAS_URL = "atlas.url";

	/** The PID of the DDSR service CamelFlow (org.eclipse.fennec.camel.flow.service). */
	public static final String FLOW_SERVICE_PID = "org.eclipse.fennec.camel.flow.service";
	/** The configuration role of a serving RSA node of Eclipse Fennec Services. */
	public static final String RSA_PROVIDER_PID = "org.eclipse.fennec.services.rsa.provider";
	/** The feature variable with the REST API of the DDSR broker (as for the component ddsr:). */
	public static final String DDSR_URL = "ddsr.url";
	/** The id of the executor: the artifact of its feature, the name of its node and provider. */
	public static final String EXECUTOR_ID = "executor.id";
	/** The port the executor serves CamelFlow on. */
	public static final String SERVICE_PORT = "camelflow.port";
	/** The host consumers reach the executor at. */
	public static final String SERVICE_HOST = "camelflow.host";

	/**
	 * A runtime of the executor container: its feature name and the inventory roles it consists of
	 * beyond the base.
	 */
	public enum Variant {
		STANDARD("executor-base", "Executor runtime", "The platform base with the Feature Runtime and the deployer: "
				+ "launched by the executor container, which then installs and updates the executor's feature "
				+ "(/feature/executor.json) through the Feature Runtime", List.of(Inventory.EXECUTOR)),
		ATLAS("executor-atlas-base", "Executor runtime with the Model Atlas client",
				"The executor runtime plus the client of a Model Atlas, from which the executor gets its EMF "
						+ "models at runtime (flows resolved with runtime models); the variable " + ATLAS_URL
						+ " names the REST API of the Atlas",
				List.of(Inventory.EXECUTOR, Inventory.EXECUTOR_ATLAS)),
		DDSR("executor-ddsr-base", "Executor runtime serving the DDSR service CamelFlow",
				"The executor runtime plus the DDSR service CamelFlow: flows are deployed, withdrawn and watched "
						+ "through the DDSR broker " + DDSR_URL + " (Remote Service Admin over REST); the catalog "
						+ "is mounted at /catalog",
				List.of(Inventory.EXECUTOR, Inventory.EXECUTOR_DDSR));

		final String feature;
		final String title;
		final String description;
		final List<String> roles;

		Variant(String feature, String title, String description, List<String> roles) {
			this.feature = feature;
			this.title = title;
			this.description = description;
			this.roles = roles;
		}
	}

	private ExecutorBase() {
	}

	/**
	 * Copies the bundles of the executor runtime into the repository and writes the base feature.
	 *
	 * @return the number of bundles of the feature
	 */
	public static int write(Inventory inventory, LocalRepository repository, String version, Path output)
			throws IOException {
		return write(inventory, repository, version, output, Variant.STANDARD);
	}

	/**
	 * Copies the bundles of a variant of the executor runtime into the repository and writes its base
	 * feature.
	 *
	 * @return the number of bundles of the feature
	 */
	public static int write(Inventory inventory, LocalRepository repository, String version, Path output,
			Variant variant) throws IOException {
		if (inventory.role(Inventory.EXECUTOR).isEmpty()) {
			throw new IllegalArgumentException("The inventory has no executor runtime (executor.bndrun)");
		}
		if (variant == Variant.ATLAS && inventory.role(Inventory.EXECUTOR_ATLAS).isEmpty()) {
			throw new IllegalArgumentException("The inventory has no Model Atlas client (executor-atlas.bndrun)");
		}
		if (variant == Variant.DDSR && inventory.role(Inventory.EXECUTOR_DDSR).isEmpty()) {
			throw new IllegalArgumentException("The inventory has no CamelFlow service (executor-ddsr.bndrun)");
		}
		Map<String, Entry> bundles = new LinkedHashMap<>();
		inventory.role(Inventory.BASE).forEach(e -> bundles.putIfAbsent(e.coordinates().toString(), e));
		for (String role : variant.roles) {
			inventory.role(role).forEach(e -> bundles.putIfAbsent(e.coordinates().toString(), e));
		}
		List<String> lines = new ArrayList<>();
		for (Entry e : bundles.values()) {
			Path file = repository.install(e.file(), e.coordinates());
			lines.add("\t\t{\n\t\t\t\"id\": " + string(id(e.coordinates())) + ",\n\t\t\t\"sha256\": "
					+ string(LocalRepository.sha256(file)) + ",\n\t\t\t\"fennec.reason\": "
					+ string(reason(e)) + "\n\t\t}");
		}
		Entry framework = inventory.role(Inventory.FRAMEWORK).get(0);
		repository.install(framework.file(), framework.coordinates());
		StringBuilder sb = new StringBuilder();
		sb.append("{\n");
		sb.append("\t\"feature-resource-version\": \"1.0\",\n");
		sb.append("\t\"id\": ").append(string("org.geckoprojects.camel.platform:" + variant.feature + ":" + version)).append(",\n");
		sb.append("\t\"name\": ").append(string(variant.title)).append(",\n");
		sb.append("\t\"description\": ").append(string(variant.description)).append(",\n");
		sb.append("\t\"complete\": true,\n");
		if (variant == Variant.ATLAS) {
			// required: no default, the portal fills it like ddsr.url
			sb.append("\t\"variables\": {\n\t\t").append(string(ATLAS_URL)).append(": null\n\t},\n");
		}
		if (variant == Variant.DDSR) {
			sb.append("\t\"variables\": {\n");
			sb.append("\t\t").append(string(DDSR_URL)).append(": null,\n");
			sb.append("\t\t").append(string(EXECUTOR_ID)).append(": \"executor\",\n");
			sb.append("\t\t").append(string(SERVICE_PORT)).append(": \"9096\",\n");
			sb.append("\t\t").append(string(SERVICE_HOST)).append(": \"localhost\"\n");
			sb.append("\t},\n");
		}
		sb.append("\t\"bundles\": [\n").append(String.join(",\n", lines)).append("\n\t],\n");
		if (variant == Variant.ATLAS) {
			sb.append("\t\"configurations\": {\n");
			sb.append("\t\t").append(string(ATLAS_PID + "~atlas")).append(": {\n");
			sb.append("\t\t\t\"base.uri\": ").append(string("${" + ATLAS_URL + "}")).append("\n");
			sb.append("\t\t}\n");
			sb.append("\t},\n");
		}
		if (variant == Variant.DDSR) {
			sb.append("\t\"configurations\": {\n");
			sb.append("\t\t").append(string(FLOW_SERVICE_PID)).append(": {\n");
			sb.append("\t\t\t\"executor\": ").append(string("${" + EXECUTOR_ID + "}")).append(",\n");
			sb.append("\t\t\t\"catalog\": \"/catalog\",\n");
			sb.append("\t\t\t\"service.exported.interfaces\": \"*\",\n");
			sb.append("\t\t\t\"service.exported.configs\": \"fennec.rest\",\n");
			sb.append("\t\t\t\"ddsr.provider.name\": ").append(string("camelflow-${" + EXECUTOR_ID + "}")).append("\n");
			sb.append("\t\t},\n");
			sb.append("\t\t").append(string(RSA_PROVIDER_PID)).append(": {\n");
			sb.append("\t\t\t\"broker.url\": ").append(string("${" + DDSR_URL + "}")).append(",\n");
			sb.append("\t\t\t\"http.port\": ").append(string("${" + SERVICE_PORT + "}")).append(",\n");
			sb.append("\t\t\t\"public.host\": ").append(string("${" + SERVICE_HOST + "}")).append(",\n");
			sb.append("\t\t\t\"context.path\": \"services\",\n");
			sb.append("\t\t\t\"registry.name\": ").append(string("${" + EXECUTOR_ID + "}")).append("\n");
			sb.append("\t\t}\n");
			sb.append("\t},\n");
		}
		sb.append("\t\"extensions\": {\n");
		sb.append("\t\t\"launch-framework\": {\n");
		sb.append("\t\t\t\"kind\": \"mandatory\",\n");
		sb.append("\t\t\t\"type\": \"artifacts\",\n");
		sb.append("\t\t\t\"artifacts\": [\n");
		sb.append("\t\t\t\t{\n\t\t\t\t\t\"id\": ").append(string(id(framework.coordinates()))).append("\n\t\t\t\t}\n");
		sb.append("\t\t\t]\n");
		sb.append("\t\t}\n");
		sb.append("\t}\n");
		sb.append("}\n");
		Files.createDirectories(output.toAbsolutePath().getParent());
		Files.writeString(output, sb.toString(), StandardCharsets.UTF_8);
		return bundles.size();
	}

	private static String reason(Entry e) {
		return switch (e.role()) {
		case Inventory.BASE -> "platform";
		case Inventory.EXECUTOR_ATLAS -> "atlas";
		case Inventory.EXECUTOR_DDSR -> "ddsr";
		default -> "executor";
		};
	}

	private static String id(MavenCoordinates c) {
		return c.classifier() == null ? c.toString()
				: c.groupId() + ":" + c.artifactId() + ":" + c.type() + ":" + c.classifier() + ":" + c.version();
	}

	private static String string(String s) {
		return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
	}
}
