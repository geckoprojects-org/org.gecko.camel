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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.ArtifactOrigin;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogFactory;
import org.eclipse.fennec.camel.catalog.ComponentKind;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.Option;
import org.eclipse.fennec.camel.catalog.OptionKind;
import org.eclipse.fennec.camel.catalog.scanner.Inventory.Entry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CatalogScannerTest {

	/**
	 * The first literal of an enum is its default, which XMI leaves out unless the attribute is
	 * unsettable: a reader without EMF (the ddsr-flow palette) would not see kind="parameter" (#59).
	 */
	@Test
	void enumValues_areWrittenEvenWhenTheyAreTheDefault(@TempDir Path dir) throws Exception {
		CatalogFactory f = CatalogFactory.eINSTANCE;
		Catalog catalog = f.createCatalog();
		catalog.setName("c");
		Artifact artifact = f.createArtifact();
		artifact.setBsn("a");
		artifact.setOrigin(ArtifactOrigin.get(0));
		catalog.getArtifacts().add(artifact);
		ComponentTwin timer = f.createComponentTwin();
		timer.setName("timer");
		timer.setKind(ComponentKind.get(0));
		Option period = f.createOption();
		period.setName("period");
		period.setKind(OptionKind.PARAMETER);
		timer.getOptions().add(period);
		catalog.getComponents().add(timer);
		Path file = dir.resolve("c.catalog");
		CatalogScanner.save(catalog, file);
		String xmi = Files.readString(file, StandardCharsets.UTF_8);
		assertTrue(xmi.contains("name=\"period\"") && xmi.contains("kind=\"parameter\""), xmi);
		assertTrue(xmi.contains("kind=\"" + ComponentKind.get(0).getLiteral() + "\""), xmi);
		assertTrue(xmi.contains("origin=\"" + ArtifactOrigin.get(0).getLiteral() + "\""), xmi);
	}

	@Test
	void repositoryUrl_isRelativeToTheCatalog() {
		Path generated = Path.of("/build/scanner/generated");
		assertEquals("../repository/", CatalogScanner.repositoryUrl(generated.resolve("catalog/camel.catalog"),
				generated.resolve("repository")));
		assertEquals("repository/", CatalogScanner.repositoryUrl(generated.resolve("camel.catalog"),
				generated.resolve("repository")));
		assertEquals("./", CatalogScanner.repositoryUrl(generated.resolve("camel.catalog"), generated));
	}

	@Test
	void workspaceBundles_areTheOnesNotFromAMavenLayout() {
		assertTrue(CatalogScanner.isWorkspaceBundle(entry("/ws/io.minio/generated/io.minio.jar")));
		assertFalse(CatalogScanner.isWorkspaceBundle(entry("/home/u/.m2/repository/org/x/a/1.0/a-1.0.jar")));
		// cnf/local: published nowhere yet, but not built here (nslm, osgitech.rest.client)
		assertFalse(CatalogScanner.isWorkspaceBundle(entry("/ws/cnf/local/org/x/a/1.0/a-1.0.jar")));
	}

	private static Entry entry(String file) {
		return new Entry("base", "a", "1.0.0", Path.of(file), MavenCoordinates.parse("org.x:a:1.0"), false);
	}
}
