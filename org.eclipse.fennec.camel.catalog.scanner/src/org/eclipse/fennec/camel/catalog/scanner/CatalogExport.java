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
import java.nio.file.StandardCopyOption;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogPackage;

/**
 * Exports a catalog for shipping (the portal signs it into a package): {@code <name>-<version>.catalog},
 * byte for byte the scanned catalog, plus {@code <name>-<version>.catalog.sha256} with its SHA-256 in
 * the format of {@code sha256sum} ({@code <hex>  <file name>}). The digest is the one the features record
 * in their extension {@code fennec-catalog}, because the bytes are the same.
 */
public final class CatalogExport {

	/** File extension of an exported catalog. */
	public static final String EXTENSION = ".catalog";
	/** File extension of its digest. */
	public static final String DIGEST_EXTENSION = EXTENSION + ".sha256";

	/**
	 * The export.
	 *
	 * @param catalog the exported catalog file
	 * @param digestFile its digest file
	 * @param sha256 the SHA-256 of the catalog, hex
	 */
	public record Exported(Path catalog, Path digestFile, String sha256) {
	}

	private CatalogExport() {
	}

	/**
	 * Exports a scanned catalog. Name and version come from the catalog itself, so the file name cannot
	 * disagree with its content.
	 *
	 * @param catalogFile the catalog (XMI) the scanner wrote
	 * @param directory where to put the export; created if needed
	 */
	public static Exported export(Path catalogFile, Path directory) throws IOException {
		Catalog catalog = read(catalogFile);
		if (catalog.getName() == null || catalog.getVersion() == null) {
			throw new IllegalArgumentException("The catalog " + catalogFile + " has no name or no version");
		}
		String base = catalog.getName() + "-" + catalog.getVersion();
		Files.createDirectories(directory);
		Path target = directory.resolve(base + EXTENSION);
		Files.copy(catalogFile, target, StandardCopyOption.REPLACE_EXISTING);
		String sha256 = LocalRepository.sha256(target);
		Path digest = directory.resolve(base + DIGEST_EXTENSION);
		Files.writeString(digest, sha256 + "  " + target.getFileName() + "\n", StandardCharsets.US_ASCII);
		return new Exported(target, digest, sha256);
	}

	static Catalog read(Path catalogFile) throws IOException {
		ResourceSet rs = new ResourceSetImpl();
		rs.getPackageRegistry().put(CatalogPackage.eNS_URI, CatalogPackage.eINSTANCE);
		rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("*", new XMIResourceFactoryImpl());
		Resource resource = rs.createResource(URI.createFileURI(catalogFile.toAbsolutePath().toString()));
		resource.load(null);
		if (resource.getContents().isEmpty() || !(resource.getContents().get(0) instanceof Catalog catalog)) {
			throw new IOException("No catalog in " + catalogFile);
		}
		return catalog;
	}

	/**
	 * {@code CatalogExport <catalog file> <directory>}
	 */
	public static void main(String[] args) throws Exception {
		if (args.length != 2) {
			System.err.println("Usage: CatalogExport <catalog file> <directory>");
			System.exit(2);
		}
		Exported e = export(Path.of(args[0]), Path.of(args[1]));
		System.out.println("Exported " + e.catalog() + " (sha256 " + e.sha256() + ")");
	}
}
