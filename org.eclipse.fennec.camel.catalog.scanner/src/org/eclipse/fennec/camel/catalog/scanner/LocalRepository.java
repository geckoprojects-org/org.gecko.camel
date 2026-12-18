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
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

/**
 * A local repository with Maven layout, filled from a remote Maven repository. It holds the original
 * artifacts and the wrapped jars; the feature launcher installs from it.
 */
public class LocalRepository {

	public static final String MAVEN_CENTRAL = "https://repo.maven.apache.org/maven2/";

	private final Path root;
	private final URI remote;
	private final HttpClient http = HttpClient.newBuilder()
			.followRedirects(HttpClient.Redirect.NORMAL)
			.connectTimeout(Duration.ofSeconds(30))
			.build();

	/**
	 * @param root directory of the local repository
	 * @param remote base URL of the remote repository, e.g. https://repo.maven.apache.org/maven2/
	 */
	public LocalRepository(Path root, String remote) {
		this.root = root;
		this.remote = URI.create(remote.endsWith("/") ? remote : remote + "/");
	}

	public Path root() {
		return root;
	}

	public URI remote() {
		return remote;
	}

	public Path path(MavenCoordinates c) {
		return root.resolve(c.repositoryPath());
	}

	/**
	 * Returns the local file, downloading it first if it is not there yet.
	 */
	public Path fetch(MavenCoordinates c) throws IOException, InterruptedException {
		Path target = path(c);
		if (Files.isRegularFile(target) && Files.size(target) > 0) {
			return target;
		}
		Files.createDirectories(target.getParent());
		URI uri = remote.resolve(c.repositoryPath());
		HttpResponse<InputStream> response = http.send(HttpRequest.newBuilder(uri).GET().build(),
				HttpResponse.BodyHandlers.ofInputStream());
		try (InputStream in = response.body()) {
			if (response.statusCode() != 200) {
				throw new IOException("HTTP " + response.statusCode() + " for " + uri);
			}
			Path tmp = Files.createTempFile(target.getParent(), c.artifactId(), ".part");
			Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
			Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		}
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
