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

import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Reads a Karaf features file and expands features into the bundles they list, as the source of
 * which artifacts go into the repository and how plain jars are wrapped. Karaf itself is not used.
 */
public class KarafFeatures {

	/**
	 * A bundle entry of a feature: its Maven coordinates and, for a {@code wrap:} entry, the bnd
	 * instructions after the {@code $}.
	 */
	public record BundleRef(String location, MavenCoordinates coordinates, Map<String, String> wrapInstructions) {

		public boolean isWrap() {
			return wrapInstructions != null;
		}
	}

	/**
	 * A feature: its own bundles and the features it depends on.
	 */
	public record Feature(String name, String version, List<BundleRef> bundles, List<String> features) {
	}

	private final Map<String, Feature> features = new LinkedHashMap<>();

	public static KarafFeatures parse(InputStream in) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.parse(in);
		KarafFeatures result = new KarafFeatures();
		NodeList children = doc.getDocumentElement().getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node n = children.item(i);
			if (n instanceof Element e && "feature".equals(e.getLocalName())) {
				Feature f = readFeature(e);
				result.features.putIfAbsent(f.name(), f);
			}
		}
		return result;
	}

	private static Feature readFeature(Element e) {
		List<BundleRef> bundles = new ArrayList<>();
		List<String> deps = new ArrayList<>();
		NodeList children = e.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			if (children.item(i) instanceof Element c) {
				String text = c.getTextContent().trim();
				if ("bundle".equals(c.getLocalName())) {
					bundles.add(parseBundle(text));
				} else if ("feature".equals(c.getLocalName())) {
					deps.add(text);
				}
			}
		}
		return new Feature(e.getAttribute("name"), e.getAttribute("version"), bundles, deps);
	}

	/**
	 * Parses {@code mvn:...} or {@code wrap:mvn:...$Header=value&Header=value}.
	 */
	static BundleRef parseBundle(String location) {
		if (location.startsWith("wrap:")) {
			String rest = location.substring(5);
			int dollar = rest.indexOf('$');
			String url = dollar < 0 ? rest : rest.substring(0, dollar);
			Map<String, String> instructions = new LinkedHashMap<>();
			if (dollar >= 0) {
				for (String pair : rest.substring(dollar + 1).split("&")) {
					int eq = pair.indexOf('=');
					if (eq > 0) {
						instructions.put(pair.substring(0, eq),
								URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
					}
				}
			}
			return new BundleRef(location, MavenCoordinates.parseMvnUrl(url), instructions);
		}
		return new BundleRef(location, MavenCoordinates.parseMvnUrl(location), null);
	}

	public Feature feature(String name) {
		return features.get(name);
	}

	public Collection<Feature> features() {
		return Collections.unmodifiableCollection(features.values());
	}

	/**
	 * Expands features into the bundles of their closure, in feature order, each Maven coordinate once.
	 *
	 * @param names the features to expand
	 * @param excluded features to leave out together with what only they bring in (e.g. spifly)
	 * @param missing collects the names of referenced features this file does not define
	 */
	public List<BundleRef> expand(Collection<String> names, Set<String> excluded, Set<String> missing) {
		Map<String, BundleRef> bundles = new LinkedHashMap<>();
		Set<String> visited = new LinkedHashSet<>();
		for (String name : names) {
			expand(name, excluded, missing, visited, bundles);
		}
		return new ArrayList<>(bundles.values());
	}

	/**
	 * Expands one feature (and the features it depends on) into its bundles.
	 */
	public List<BundleRef> expand(String name, Set<String> excluded, Set<String> missing) {
		return expand(List.of(name), excluded, missing);
	}

	private void expand(String name, Set<String> excluded, Set<String> missing, Set<String> visited,
			Map<String, BundleRef> bundles) {
		if (excluded.contains(name) || !visited.add(name)) {
			return;
		}
		Feature f = features.get(name);
		if (f == null) {
			missing.add(name);
			return;
		}
		for (String dep : f.features()) {
			expand(dep, excluded, missing, visited, bundles);
		}
		for (BundleRef b : f.bundles()) {
			bundles.putIfAbsent(b.coordinates().toString(), b);
		}
	}

	/**
	 * For each bundle, the first of the given features that brings it in.
	 */
	public Map<String, String> owners(List<String> names, Set<String> excluded) {
		Map<String, String> owner = new HashMap<>();
		for (String name : names) {
			for (BundleRef b : expand(name, excluded, new LinkedHashSet<>())) {
				owner.putIfAbsent(b.coordinates().toString(), name);
			}
		}
		return owner;
	}
}
