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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.fennec.camel.catalog.scanner.ExecutorBase.Variant;
import org.eclipse.fennec.camel.catalog.scanner.Inventory.Entry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExecutorBaseTest {

	@TempDir
	Path dir;

	@Test
	void standard_baseAndExecutorRuntime() throws Exception {
		Inventory inventory = inventory(true);
		Path out = dir.resolve("executor-base.json");
		assertEquals(2, ExecutorBase.write(inventory, new LocalRepository(dir.resolve("repo")), "1.0.0", out));
		String json = Files.readString(out, StandardCharsets.UTF_8);
		assertTrue(json.contains("\"org.geckoprojects.camel.platform:executor-base:1.0.0\""), json);
		assertFalse(json.contains("atlas"), json);
		assertFalse(json.contains("\"variables\""), json);
		assertFalse(json.contains("\"configurations\""), json);
	}

	@Test
	void atlas_addsTheClientItsVariableAndConfiguration() throws Exception {
		Inventory inventory = inventory(true);
		Path out = dir.resolve("executor-atlas-base.json");
		assertEquals(3, ExecutorBase.write(inventory, new LocalRepository(dir.resolve("repo")), "1.0.0", out,
				Variant.ATLAS));
		String json = Files.readString(out, StandardCharsets.UTF_8);
		assertTrue(json.contains("\"org.geckoprojects.camel.platform:executor-atlas-base:1.0.0\""), json);
		assertTrue(json.contains("\"variables\": {\n\t\t\"atlas.url\": null\n\t}"), json);
		assertTrue(json.contains("\"org.eclipse.fennec.model.atlas.rest.client~atlas\": {\n\t\t\t\"base.uri\": \"${atlas.url}\""),
				json);
		assertTrue(json.contains("\"fennec.reason\": \"atlas\""), json);
		assertTrue(json.contains("\"fennec.reason\": \"executor\""), json);
		assertTrue(json.contains("\"fennec.reason\": \"platform\""), json);
		assertTrue(Files.isRegularFile(dir.resolve("repo/org/example/atlas.client/1.0.0/atlas.client-1.0.0.jar")),
				"the client is in the repository");
	}

	@Test
	void atlas_withoutTheClientInTheInventory() throws Exception {
		Inventory inventory = inventory(false);
		assertThrows(IllegalArgumentException.class, () -> ExecutorBase.write(inventory,
				new LocalRepository(dir.resolve("repo")), "1.0.0", dir.resolve("x.json"), Variant.ATLAS));
	}

	@Test
	void ddsr_servesCamelFlowWithItsVariablesAndConfigurations() throws Exception {
		Inventory inventory = inventory(true);
		Path out = dir.resolve("executor-ddsr-base.json");
		assertEquals(3, ExecutorBase.write(inventory, new LocalRepository(dir.resolve("repo")), "1.0.0", out,
				Variant.DDSR));
		String json = Files.readString(out, StandardCharsets.UTF_8);
		assertTrue(json.contains("\"org.geckoprojects.camel.platform:executor-ddsr-base:1.0.0\""), json);
		assertTrue(json.contains("\"ddsr.url\": null"), json);
		assertTrue(json.contains("\"executor.id\": \"executor\""), json);
		assertTrue(json.contains("\"org.eclipse.fennec.camel.flow.service\": {\n\t\t\t\"executor\": \"${executor.id}\""), json);
		assertTrue(json.contains("\"service.exported.configs\": \"fennec.rest\""), json);
		assertTrue(json.contains("\"broker.url\": \"${ddsr.url}\""), json);
		assertTrue(json.contains("\"fennec.reason\": \"ddsr\""), json);
		assertFalse(json.contains("atlas"), json);
	}

	@Test
	void ddsr_withoutTheServiceInTheInventory() throws Exception {
		Inventory inventory = inventory(false);
		assertThrows(IllegalArgumentException.class, () -> ExecutorBase.write(inventory,
				new LocalRepository(dir.resolve("repo")), "1.0.0", dir.resolve("x.json"), Variant.DDSR));
	}

	@Test
	void theClientIsNotInTheCatalog() throws Exception {
		assertEquals(List.of("org.example:base:1.0.0"),
				inventory(true).artifacts().keySet().stream().filter(k -> !k.contains("felix")).toList());
	}

	private Inventory inventory(boolean withAtlas) throws Exception {
		List<Entry> entries = new ArrayList<>();
		entries.add(entry(Inventory.FRAMEWORK, "org.apache.felix:org.apache.felix.framework:7.0.5"));
		entries.add(entry(Inventory.BASE, "org.example:base:1.0.0"));
		entries.add(entry(Inventory.EXECUTOR, "org.example:deployer:1.0.0"));
		if (withAtlas) {
			entries.add(entry(Inventory.EXECUTOR_ATLAS, "org.example:atlas.client:1.0.0"));
			entries.add(entry(Inventory.EXECUTOR_DDSR, "org.example:flow.service:1.0.0"));
		}
		return new Inventory(entries);
	}

	private Entry entry(String role, String gav) throws Exception {
		MavenCoordinates c = MavenCoordinates.parse(gav);
		Path file = dir.resolve("src").resolve(c.artifactId() + ".jar");
		Files.createDirectories(file.getParent());
		Files.writeString(file, gav, StandardCharsets.UTF_8);
		return new Entry(role, c.artifactId(), c.version(), file, c, false);
	}
}
