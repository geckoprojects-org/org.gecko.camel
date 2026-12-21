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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The bundles of the release gate, as the inventory task of the build lists them from the resolved
 * bndruns: one line per bundle and role, {@code role TAB bsn TAB version TAB file TAB gav TAB root}.
 * Roles are {@code framework}, {@code base}, {@code executor}, {@code executor-atlas}, {@code executor-ddsr} and {@code adapter:<name>}; {@code root} marks the bundles
 * an adapter requires by identity (its component bundle and deliberately shipped dependencies).
 */
public record Inventory(List<Entry> entries) {

	public static final String FRAMEWORK = "framework";
	public static final String BASE = "base";
	public static final String ADAPTER_PREFIX = "adapter:";
	/** The bundles of the executor runtime beyond the base: into the repository, not into the catalog. */
	public static final String EXECUTOR = "executor";
	/**
	 * The bundles of the executor runtime with the Model Atlas client beyond the base and the executor
	 * runtime: into the repository, not into the catalog.
	 */
	public static final String EXECUTOR_ATLAS = "executor-atlas";

	/** The bundles of the executor variant serving the DDSR service CamelFlow beyond the executor. */
	public static final String EXECUTOR_DDSR = "executor-ddsr";

	public record Entry(String role, String bsn, String version, Path file, MavenCoordinates coordinates, boolean root) {
	}

	public static Inventory read(Path file) throws IOException {
		List<Entry> entries = new ArrayList<>();
		for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
			if (line.isBlank()) {
				continue;
			}
			String[] p = line.split("\t", -1);
			if (p.length != 6) {
				throw new IOException("Malformed inventory line: " + line);
			}
			entries.add(new Entry(p[0], p[1], p[2], Path.of(p[3]), MavenCoordinates.parse(p[4]), "root".equals(p[5])));
		}
		return new Inventory(entries);
	}

	/**
	 * The entries of one role.
	 */
	public List<Entry> role(String role) {
		return entries.stream().filter(e -> e.role().equals(role)).toList();
	}

	/**
	 * The adapters, by name, with their bundles.
	 */
	public Map<String, List<Entry>> adapters() {
		Map<String, List<Entry>> result = new LinkedHashMap<>();
		for (Entry e : entries) {
			if (e.role().startsWith(ADAPTER_PREFIX)) {
				result.computeIfAbsent(e.role().substring(ADAPTER_PREFIX.length()), k -> new ArrayList<>()).add(e);
			}
		}
		return result;
	}

	/**
	 * Every artifact of the catalog once, by its Maven coordinates, in inventory order: the executor
	 * runtime only where the base or an adapter has the same bundle.
	 */
	public Map<String, Entry> artifacts() {
		Map<String, Entry> result = new LinkedHashMap<>();
		entries.stream().filter(e -> !e.role().equals(EXECUTOR) && !e.role().equals(EXECUTOR_ATLAS)
				&& !e.role().equals(EXECUTOR_DDSR)).forEach(e -> result.putIfAbsent(e.coordinates().toString(), e));
		return result;
	}

	/**
	 * The Maven coordinates of the entries of one role.
	 */
	public Set<String> coordinates(String role) {
		Set<String> result = new LinkedHashSet<>();
		role(role).forEach(e -> result.add(e.coordinates().toString()));
		return result;
	}
}
