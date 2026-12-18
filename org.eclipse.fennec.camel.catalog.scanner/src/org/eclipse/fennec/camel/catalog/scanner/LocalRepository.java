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
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * The repository of the catalog, with Maven layout: every artifact of the catalog, from which the
 * feature launcher installs.
 */
public class LocalRepository {

	private final Path root;

	public LocalRepository(Path root) {
		this.root = root;
	}

	public Path root() {
		return root;
	}

	public Path path(MavenCoordinates c) {
		return root.resolve(c.repositoryPath());
	}

	/**
	 * Copies a file into the repository under the given coordinates, unless the same content is
	 * there already.
	 */
	public Path install(Path source, MavenCoordinates c) throws IOException {
		Path target = path(c);
		if (Files.isRegularFile(target) && sha256(target).equals(sha256(source))) {
			return target;
		}
		Files.createDirectories(target.getParent());
		Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
		return target;
	}

	/**
	 * Hex SHA-256 of a file.
	 */
	public static String sha256(Path file) throws IOException {
		try (InputStream in = Files.newInputStream(file)) {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] buffer = new byte[64 * 1024];
			int n;
			while ((n = in.read(buffer)) > 0) {
				md.update(buffer, 0, n);
			}
			return HexFormat.of().formatHex(md.digest());
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
