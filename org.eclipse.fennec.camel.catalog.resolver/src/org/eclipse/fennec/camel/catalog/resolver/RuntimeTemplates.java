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

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.ComponentKind;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.RuntimeTemplate;
import org.eclipse.fennec.camel.catalog.TemplateConfiguration;
import org.eclipse.fennec.camel.catalog.TemplateVariable;
import org.eclipse.fennec.camel.flow.Choice;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Filter;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.Step;
import org.eclipse.fennec.camel.flow.To;
import org.eclipse.fennec.camel.flow.When;

/**
 * The runtime templates a flow needs: for every endpoint whose component has templates in the catalog
 * (e.g. emf-repo on H2), the template of the backend the endpoint names ({@value #BACKEND}), or the
 * only one. The configurations of a template are instantiated per endpoint: {@code @{path}},
 * {@code @{scheme}} and {@code @{<parameter>}} are replaced by the endpoint; {@code ${name}} stays
 * for the launcher (variables of the feature), {@code $[secret:name]} for the interpolation plugin of
 * ConfigAdmin. Endpoints with the same configurations (one repository used twice) share them.
 */
public final class RuntimeTemplates {

	/** The endpoint parameter that selects the backend of a component with several templates. */
	public static final String BACKEND = "backend";

	private static final Pattern ENDPOINT_PLACEHOLDER = Pattern.compile("@\\{([^}]+)\\}");

	/**
	 * A template applied to an endpoint.
	 *
	 * @param component the scheme
	 * @param path the path of the endpoint
	 * @param template the template
	 */
	public record Use(String component, String path, RuntimeTemplate template) {
	}

	/**
	 * The templates of a flow, applied.
	 *
	 * @param uses the templates and the endpoints they are applied to
	 * @param configurations PID to properties (JSON object text), in order
	 * @param variables the variables of the feature, by name (no secrets)
	 * @param secrets the secrets the runtime must provide, by name
	 * @param failure why the templates cannot be applied, or null
	 */
	public record Applied(List<Use> uses, Map<String, String> configurations, Map<String, TemplateVariable> variables,
			Map<String, TemplateVariable> secrets, String failure) {

		public boolean isApplied() {
			return failure == null;
		}

		public boolean isEmpty() {
			return uses.isEmpty();
		}
	}

	private RuntimeTemplates() {
	}

	/**
	 * Applies the templates of the catalog to the endpoints of a flow.
	 */
	public static Applied of(Catalog catalog, Flow flow) {
		return of(catalog, List.of(flow));
	}

	/**
	 * Applies the templates of the catalog to the endpoints of several flows, for one feature (one
	 * executor). Configurations are shared by PID; the same PID with other properties is a failure.
	 * Variables are per feature: flows on the same backend share them (one database per executor); the
	 * same variable name with another meaning (secret or not, other default) is a failure.
	 */
	public static Applied of(Catalog catalog, Collection<Flow> flows) {
		boolean several = flows.size() > 1;
		List<Use> uses = new ArrayList<>();
		Map<String, String> configurations = new LinkedHashMap<>();
		Map<String, TemplateVariable> variables = new LinkedHashMap<>();
		Map<String, TemplateVariable> secrets = new LinkedHashMap<>();
		for (Flow flow : flows) {
			List<Endpoint> endpoints = new ArrayList<>();
			for (Route route : flow.getRoutes()) {
				if (route.getFrom() != null) {
					endpoints.add(route.getFrom());
				}
				endpoints(route.getSteps(), endpoints);
			}
			String prefix = several ? "flow " + flow.getId() + ", " : "";
			String failure = apply(catalog, endpoints, prefix, uses, configurations, variables, secrets);
			if (failure != null) {
				return failure(failure);
			}
		}
		return new Applied(uses, configurations, variables, secrets, null);
	}

	private static String apply(Catalog catalog, List<Endpoint> endpoints, String prefix, List<Use> uses,
			Map<String, String> configurations, Map<String, TemplateVariable> variables,
			Map<String, TemplateVariable> secrets) {
		for (Endpoint endpoint : endpoints) {
			Optional<ComponentTwin> twin = catalog.getComponents().stream()
					.filter(c -> c.getKind() == ComponentKind.COMPONENT && c.getName().equals(endpoint.getScheme()))
					.findFirst();
			if (twin.isEmpty() || twin.get().getTemplates().isEmpty()) {
				continue;
			}
			String where = prefix + endpoint.getScheme() + ":" + endpoint.getPath();
			String backend = parameter(endpoint, BACKEND);
			List<RuntimeTemplate> templates = twin.get().getTemplates();
			RuntimeTemplate template;
			if (backend != null) {
				template = templates.stream().filter(t -> backend.equals(t.getName())).findFirst().orElse(null);
				if (template == null) {
					return where + ": no template for backend " + backend + " (" + names(templates) + ")";
				}
			} else if (templates.size() == 1) {
				template = templates.get(0);
			} else {
				return where + ": choose the backend with the parameter " + BACKEND + " (" + names(templates) + ")";
			}
			if (uses.stream().noneMatch(u -> u.component().equals(endpoint.getScheme()) && u.path().equals(endpoint.getPath())
					&& u.template() == template)) {
				uses.add(new Use(endpoint.getScheme(), endpoint.getPath(), template));
			}
			for (TemplateConfiguration c : template.getConfigurations()) {
				String pid;
				String properties;
				try {
					pid = substitute(c.getPid(), endpoint, false);
					properties = substitute(c.getProperties(), endpoint, true);
				} catch (IllegalArgumentException e) {
					return where + ", template " + template.getName() + ": " + e.getMessage();
				}
				String existing = configurations.putIfAbsent(pid, properties);
				if (existing != null && !existing.equals(properties)) {
					return where + ": configuration " + pid + " differs from the one of another endpoint";
				}
			}
			for (TemplateVariable v : template.getVariables()) {
				TemplateVariable other = variables.containsKey(v.getName()) ? variables.get(v.getName()) : secrets.get(v.getName());
				if (other != null && (other.isSecret() != v.isSecret() || !Objects.equals(other.getDefaultValue(), v.getDefaultValue()))) {
					return where + ", template " + template.getName() + ": variable " + v.getName()
							+ " means something else in another template";
				}
				(v.isSecret() ? secrets : variables).putIfAbsent(v.getName(), v);
			}
		}
		return null;
	}

	private static Applied failure(String failure) {
		return new Applied(List.of(), Map.of(), Map.of(), Map.of(), failure);
	}

	private static String names(List<RuntimeTemplate> templates) {
		return String.join(", ", templates.stream().map(RuntimeTemplate::getName).toList());
	}

	private static void endpoints(List<Step> steps, List<Endpoint> endpoints) {
		for (Step step : steps) {
			if (step instanceof To to && to.getEndpoint() != null) {
				endpoints.add(to.getEndpoint());
			} else if (step instanceof Filter filter) {
				endpoints(filter.getSteps(), endpoints);
			} else if (step instanceof Choice choice) {
				for (When when : choice.getWhens()) {
					endpoints(when.getSteps(), endpoints);
				}
				endpoints(choice.getOtherwise(), endpoints);
			}
		}
	}

	private static String parameter(Endpoint endpoint, String name) {
		return endpoint.getParameters().stream().filter(p -> name.equals(p.getName())).map(Property::getValue)
				.findFirst().orElse(null);
	}

	private static String substitute(String text, Endpoint endpoint, boolean json) {
		Matcher m = ENDPOINT_PLACEHOLDER.matcher(text);
		StringBuilder sb = new StringBuilder();
		while (m.find()) {
			String name = m.group(1);
			String value = switch (name) {
			case "path" -> endpoint.getPath();
			case "scheme" -> endpoint.getScheme();
			default -> parameter(endpoint, name);
			};
			if (value == null) {
				throw new IllegalArgumentException("the endpoint has no " + name + " for @{" + name + "}");
			}
			m.appendReplacement(sb, Matcher.quoteReplacement(json ? escape(value) : value));
		}
		m.appendTail(sb);
		return sb.toString();
	}

	private static String escape(String s) {
		StringBuilder sb = new StringBuilder();
		for (char c : s.toCharArray()) {
			switch (c) {
			case '"' -> sb.append("\\\"");
			case '\\' -> sb.append("\\\\");
			default -> {
				if (c < 0x20) {
					sb.append(String.format("\\u%04x", (int) c));
				} else {
					sb.append(c);
				}
			}
			}
		}
		return sb.toString();
	}
}
