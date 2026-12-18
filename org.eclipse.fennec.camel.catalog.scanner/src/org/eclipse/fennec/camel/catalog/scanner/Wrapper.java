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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

import aQute.bnd.osgi.Analyzer;
import aQute.bnd.osgi.Constants;
import aQute.bnd.osgi.Jar;

/**
 * Turns a plain jar into a bundle with bnd, following the instructions of a Karaf {@code wrap:}
 * entry, with the defaults of pax-url-wrap: {@code Import-Package: *;resolution:=optional},
 * {@code Export-Package: *}. Karaf is not involved.
 */
public class Wrapper {

	/** Instructions of a wrap URL that steer Karaf or SPI Fly, not bnd. */
	private static final List<String> NOT_BND = List.of("overwrite", "SPI-Provider", "SPI-Consumer");

	/**
	 * The bnd instructions of a wrap entry, without the ones only Karaf or SPI Fly understand.
	 */
	public static Map<String, String> bndInstructions(Map<String, String> wrapInstructions) {
		Map<String, String> result = new LinkedHashMap<>(wrapInstructions);
		NOT_BND.forEach(result::remove);
		return result;
	}

	/**
	 * Wraps {@code source} into {@code target}.
	 *
	 * @param wrapInstructions instructions of the wrap URL (after the {@code $})
	 */
	public void wrap(Path source, Path target, Map<String, String> wrapInstructions) throws Exception {
		Map<String, String> instructions = bndInstructions(wrapInstructions);
		boolean merge = "merge".equals(wrapInstructions.get("overwrite"));
		try (Jar jar = new Jar(source.toFile()); Analyzer analyzer = new Analyzer(jar)) {
			Manifest original = jar.getManifest();
			if (merge && original != null) {
				// keep the headers of the original manifest unless an instruction overrides them
				for (Map.Entry<Object, Object> e : original.getMainAttributes().entrySet()) {
					String key = ((Attributes.Name) e.getKey()).toString();
					if (!Attributes.Name.MANIFEST_VERSION.toString().equals(key)) {
						analyzer.setProperty(key, e.getValue().toString());
					}
				}
			}
			instructions.forEach(analyzer::setProperty);
			if (analyzer.getProperty(Constants.IMPORT_PACKAGE) == null) {
				analyzer.setProperty(Constants.IMPORT_PACKAGE, "*;resolution:=optional");
			}
			if (analyzer.getProperty(Constants.EXPORT_PACKAGE) == null) {
				analyzer.setProperty(Constants.EXPORT_PACKAGE, "*");
			}
			analyzer.setProperty(Constants.NOEXTRAHEADERS, "true");
			Manifest manifest = analyzer.calcManifest();
			if (!analyzer.isOk()) {
				throw new IllegalStateException("bnd could not wrap " + source + ": " + analyzer.getErrors());
			}
			jar.setManifest(manifest);
			Files.createDirectories(target.getParent());
			jar.write(target.toFile());
		}
	}
}
