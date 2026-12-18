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

import java.util.Objects;

/**
 * Maven coordinates as Karaf writes them: {@code mvn:groupId/artifactId/version[/type[/classifier]]}.
 */
public record MavenCoordinates(String groupId, String artifactId, String version, String type, String classifier) {

	public MavenCoordinates {
		Objects.requireNonNull(groupId);
		Objects.requireNonNull(artifactId);
		Objects.requireNonNull(version);
		type = type == null || type.isEmpty() ? "jar" : type;
		classifier = classifier == null || classifier.isEmpty() ? null : classifier;
	}

	/**
	 * Parses {@code mvn:g/a/v[/type[/classifier]]}; the {@code mvn:} prefix is optional.
	 */
	public static MavenCoordinates parseMvnUrl(String url) {
		String s = url.startsWith("mvn:") ? url.substring(4) : url;
		String[] p = s.split("/");
		if (p.length < 3) {
			throw new IllegalArgumentException("Not a Maven URL: " + url);
		}
		return new MavenCoordinates(p[0], p[1], p[2], p.length > 3 ? p[3] : null, p.length > 4 ? p[4] : null);
	}

	/**
	 * The same coordinates with another classifier.
	 */
	public MavenCoordinates withClassifier(String newClassifier) {
		return new MavenCoordinates(groupId, artifactId, version, type, newClassifier);
	}

	/**
	 * Path of the file in a repository with Maven layout.
	 */
	public String repositoryPath() {
		return groupId.replace('.', '/') + "/" + artifactId + "/" + version + "/" + fileName();
	}

	public String fileName() {
		return artifactId + "-" + version + (classifier == null ? "" : "-" + classifier) + "." + type;
	}

	@Override
	public String toString() {
		return groupId + ":" + artifactId + ":" + version + (classifier == null ? "" : ":" + classifier);
	}
}
