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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CatalogExportTest {

	private static Path scanned(Path dir, String name, String version) throws Exception {
		Catalog catalog = CatalogFactory.eINSTANCE.createCatalog();
		catalog.setName(name);
		catalog.setVersion(version);
		catalog.setCamelVersion("4.18.4");
		Path file = dir.resolve("scanned.catalog");
		CatalogScanner.save(catalog, file);
		return file;
	}

	@Test
	void exportsNameVersionAndTheDigestTheFeaturesRecord(@TempDir Path dir) throws Exception {
		Path scanned = scanned(dir, "camel-4.18.4", "1.2.0");

		CatalogExport.Exported e = CatalogExport.export(scanned, dir.resolve("export"));

		assertEquals(dir.resolve("export/camel-4.18.4-1.2.0.catalog"), e.catalog());
		assertEquals(dir.resolve("export/camel-4.18.4-1.2.0.catalog.sha256"), e.digestFile());
		assertArrayEquals(Files.readAllBytes(scanned), Files.readAllBytes(e.catalog()), "not the scanned bytes");
		assertEquals(LocalRepository.sha256(scanned), e.sha256(), "not the digest of the scanned catalog");
		assertEquals(e.sha256() + "  camel-4.18.4-1.2.0.catalog\n",
				Files.readString(e.digestFile(), StandardCharsets.US_ASCII), "not in sha256sum format");
	}

	@Test
	void exportAgainReplaces(@TempDir Path dir) throws Exception {
		Path out = dir.resolve("export");
		CatalogExport.export(scanned(dir, "camel-4.18.4", "1.0.0"), out);
		CatalogExport.Exported again = CatalogExport.export(scanned(dir, "camel-4.18.4", "1.0.0"), out);
		assertEquals(LocalRepository.sha256(again.catalog()), again.sha256());
	}

	@Test
	void catalogWithoutVersion_isRefused(@TempDir Path dir) throws Exception {
		Path scanned = scanned(dir, "camel-4.18.4", null);
		assertThrows(IllegalArgumentException.class, () -> CatalogExport.export(scanned, dir.resolve("export")));
	}
}
