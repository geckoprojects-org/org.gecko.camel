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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogFactory;
import org.junit.jupiter.api.Test;

/**
 * The scanner names the repository relative to the catalog (#49); the resolver resolves it against the
 * location the catalog was loaded from.
 */
class RepositoryUriTest {

	@Test
	void relativeUrl_resolvedAgainstTheCatalog() {
		Catalog catalog = CatalogFactory.eINSTANCE.createCatalog();
		Resource resource = new XMIResourceImpl(URI.createFileURI("/release/catalog/camel-4.18.4-1.0.0.catalog"));
		resource.getContents().add(catalog);
		assertEquals("file:/release/repository/", FeatureWriter.repositoryUri(catalog, "../repository/").toString());
	}

	@Test
	void absoluteUrl_staysAsItIs() {
		Catalog catalog = CatalogFactory.eINSTANCE.createCatalog();
		assertEquals("file:///opt/repo/", FeatureWriter.repositoryUri(catalog, "file:///opt/repo/").toString());
	}

	@Test
	void relativeUrl_withoutLocation_isAnError() {
		Catalog catalog = CatalogFactory.eINSTANCE.createCatalog();
		assertThrows(IllegalStateException.class, () -> FeatureWriter.repositoryUri(catalog, "../repository/"));
	}
}
