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
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.camel.util.json.JsonObject;
import org.apache.camel.util.json.Jsoner;
import org.eclipse.fennec.camel.catalog.CatalogFactory;
import org.eclipse.fennec.camel.catalog.RuntimeTemplate;
import org.eclipse.fennec.camel.catalog.TemplateConfiguration;
import org.eclipse.fennec.camel.catalog.TemplateVariable;

/**
 * Reads a runtime template of an adapter ({@code templates/<backend>.json} in the adapter project):
 * the component it belongs to, its variables and its configurations. Checks that every variable a
 * configuration uses is declared, as variable ({@code ${name}}) or as secret ({@code $[secret:name]}).
 */
public final class TemplateReader {

	private static final Pattern VARIABLE = Pattern.compile("\\$\\{([^}]+)\\}");
	private static final Pattern SECRET = Pattern.compile("\\$\\[secret:([^\\]]+)\\]");

	/**
	 * A template and the component it belongs to.
	 */
	public record Template(String component, RuntimeTemplate template) {
	}

	private TemplateReader() {
	}

	/**
	 * Reads a template.
	 *
	 * @param file the template
	 * @param adapter the name of the adapter it comes from
	 */
	public static Template read(Path file, String adapter) throws IOException {
		JsonObject json;
		try {
			json = (JsonObject) Jsoner.deserialize(Files.readString(file, StandardCharsets.UTF_8));
		} catch (Exception e) {
			throw new IOException("Not a template: " + file + ": " + e.getMessage(), e);
		}
		CatalogFactory factory = CatalogFactory.eINSTANCE;
		RuntimeTemplate t = factory.createRuntimeTemplate();
		t.setName(required(json, "name", file));
		t.setDescription(json.getString("description"));
		t.setAdapter(adapter);
		JsonObject variables = json.getMap("variables") == null ? new JsonObject() : new JsonObject(json.getMap("variables"));
		for (Map.Entry<String, Object> v : variables.entrySet()) {
			JsonObject d = new JsonObject(asMap(v.getValue()));
			TemplateVariable variable = factory.createTemplateVariable();
			variable.setName(v.getKey());
			variable.setDescription(d.getString("description"));
			variable.setSecret(Boolean.TRUE.equals(d.getBoolean("secret")));
			Object def = d.get("default");
			variable.setDefaultValue(def == null ? null : def.toString());
			t.getVariables().add(variable);
		}
		JsonObject configurations = new JsonObject(asMap(json.get("configurations")));
		Set<String> used = new LinkedHashSet<>();
		Set<String> secrets = new LinkedHashSet<>();
		for (Map.Entry<String, Object> c : configurations.entrySet()) {
			TemplateConfiguration configuration = factory.createTemplateConfiguration();
			configuration.setPid(c.getKey());
			String properties = Jsoner.serialize(new JsonObject(asMap(c.getValue())));
			configuration.setProperties(properties);
			collect(VARIABLE, c.getKey() + properties, used);
			collect(SECRET, properties, secrets);
			t.getConfigurations().add(configuration);
		}
		for (String name : used) {
			if (t.getVariables().stream().noneMatch(v -> v.getName().equals(name) && !v.isSecret())) {
				throw new IOException(file + ": ${" + name + "} is not declared as variable");
			}
		}
		for (String name : secrets) {
			if (t.getVariables().stream().noneMatch(v -> v.getName().equals(name) && v.isSecret())) {
				throw new IOException(file + ": $[secret:" + name + "] is not declared as secret");
			}
		}
		return new Template(required(json, "component", file), t);
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> asMap(Object o) throws IOException {
		if (o instanceof Map<?, ?> m) {
			return (Map<String, Object>) m;
		}
		throw new IOException("Expected a JSON object: " + o);
	}

	private static void collect(Pattern pattern, String text, Set<String> names) {
		Matcher m = pattern.matcher(text);
		while (m.find()) {
			names.add(m.group(1));
		}
	}

	private static String required(JsonObject json, String key, Path file) throws IOException {
		String value = json.getString(key);
		if (value == null || value.isBlank()) {
			throw new IOException(file + ": missing " + key);
		}
		return value;
	}
}
