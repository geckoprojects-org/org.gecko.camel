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

import java.nio.file.Path;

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
}
