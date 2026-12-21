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

import java.nio.file.Path;

import org.eclipse.fennec.camel.catalog.scanner.Inventory.Entry;
import org.junit.jupiter.api.Test;

class CatalogScannerTest {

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
