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
package org.eclipse.fennec.camel.flow.requirement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.fennec.camel.flow.Choice;
import org.eclipse.fennec.camel.flow.DataFormatRef;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Filter;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.Marshal;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.SetBody;
import org.eclipse.fennec.camel.flow.SetHeader;
import org.eclipse.fennec.camel.flow.Step;
import org.eclipse.fennec.camel.flow.To;
import org.eclipse.fennec.camel.flow.Unmarshal;
import org.eclipse.fennec.camel.flow.When;

/**
 * A functional requirement of a flow: a component (by scheme), a language or a data format (by
 * name), or an EMF model (by namespace URI, from the property {@value #MODEL_PROPERTY} of a data
 * format reference or of an endpoint: comma-separated there, for components that work on several
 * models, e.g. a transformation). The steps of Camel core (filter, choice, log, setBody ...) bring none: the base
 * of the target platform has them.
 *
 * @param namespace camel.component, camel.language, camel.dataformat or the generated package
 *            namespace of EMF models
 * @param name the scheme or name
 * @param usage where the flow uses it, e.g. route r1, from
 */
public record FunctionalRequirement(String namespace, String name, String usage) {

	public static final String COMPONENT = "camel.component";
	public static final String LANGUAGE = "camel.language";
	public static final String DATAFORMAT = "camel.dataformat";
	/** The capability every generated EMF model bundle provides, with the attribute uri. */
	public static final String MODEL = "org.eclipse.emf.ecore.generated_package";
	/** The property of a data format reference or an endpoint that names the model(s) it works on. */
	public static final String MODEL_PROPERTY = "nsURI";
	/**
	 * The prefix of endpoint parameters whose value is a simple expression (the arguments of ddsr:
	 * {@code arg.<parameter>}): they require the language simple, and a feature writes them in the
	 * syntax {@code $simple{...}} like every other simple expression.
	 */
	public static final String SIMPLE_PARAMETER_PREFIX = "arg.";

	public static FunctionalRequirement component(String scheme, String usage) {
		return new FunctionalRequirement(COMPONENT, scheme, usage);
	}

	public static FunctionalRequirement language(String name, String usage) {
		return new FunctionalRequirement(LANGUAGE, name, usage);
	}

	public static FunctionalRequirement dataFormat(String name, String usage) {
		return new FunctionalRequirement(DATAFORMAT, name, usage);
	}

	public static FunctionalRequirement model(String nsURI, String usage) {
		return new FunctionalRequirement(MODEL, nsURI, usage);
	}

	/**
	 * The filter on the functional capability of a component twin.
	 */
	public String filter() {
		String attribute = switch (namespace) {
		case COMPONENT -> "scheme";
		case MODEL -> "uri";
		default -> "name";
		};
		return "(" + attribute + "=" + name + ")";
	}

	/**
	 * The functional requirements of a flow, each once (the first usage is kept).
	 */
	public static List<FunctionalRequirement> of(Flow flow) {
		Map<String, FunctionalRequirement> result = new LinkedHashMap<>();
		for (Route route : flow.getRoutes()) {
			String where = "route " + route.getId();
			endpoint(route.getFrom(), where + ", from", result);
			steps(route.getSteps(), where, result);
		}
		return new ArrayList<>(result.values());
	}

	private static void steps(List<Step> steps, String where, Map<String, FunctionalRequirement> result) {
		for (Step step : steps) {
			String at = where + ", " + step.eClass().getName() + (step.getId() == null ? "" : " " + step.getId());
			if (step instanceof To to) {
				endpoint(to.getEndpoint(), at, result);
			} else if (step instanceof Filter filter) {
				expression(filter.getPredicate(), at, result);
				steps(filter.getSteps(), where, result);
			} else if (step instanceof Choice choice) {
				for (When when : choice.getWhens()) {
					expression(when.getPredicate(), at, result);
					steps(when.getSteps(), where, result);
				}
				steps(choice.getOtherwise(), where, result);
			} else if (step instanceof SetBody setBody) {
				expression(setBody.getExpression(), at, result);
			} else if (step instanceof SetHeader setHeader) {
				expression(setHeader.getExpression(), at, result);
			} else if (step instanceof Marshal marshal) {
				dataFormat(marshal.getDataFormat(), at, result);
			} else if (step instanceof Unmarshal unmarshal) {
				dataFormat(unmarshal.getDataFormat(), at, result);
			}
		}
	}

	private static void endpoint(Endpoint endpoint, String at, Map<String, FunctionalRequirement> result) {
		if (endpoint != null && endpoint.getScheme() != null) {
			add(component(endpoint.getScheme(), at), result);
			endpoint.getParameters().stream().filter(p -> MODEL_PROPERTY.equals(p.getName()) && p.getValue() != null)
					.flatMap(p -> Arrays.stream(p.getValue().split(","))).map(String::trim).filter(uri -> !uri.isEmpty())
					.forEach(uri -> add(model(uri, at), result));
			if (endpoint.getParameters().stream().anyMatch(FunctionalRequirement::isSimple)) {
				add(language("simple", at), result);
			}
		}
	}

	/** An endpoint parameter whose value is a simple expression (see {@link #SIMPLE_PARAMETER_PREFIX}). */
	public static boolean isSimple(Property parameter) {
		return parameter.getName() != null && parameter.getName().startsWith(SIMPLE_PARAMETER_PREFIX)
				&& parameter.getValue() != null;
	}

	private static void expression(Expression expression, String at, Map<String, FunctionalRequirement> result) {
		if (expression != null && expression.getLanguage() != null) {
			add(language(expression.getLanguage(), at), result);
		}
	}

	private static void dataFormat(DataFormatRef ref, String at, Map<String, FunctionalRequirement> result) {
		if (ref != null && ref.getName() != null) {
			add(dataFormat(ref.getName(), at), result);
			ref.getProperties().stream().filter(p -> MODEL_PROPERTY.equals(p.getName()) && p.getValue() != null)
					.forEach(p -> add(model(p.getValue(), at), result));
		}
	}

	private static void add(FunctionalRequirement r, Map<String, FunctionalRequirement> result) {
		result.putIfAbsent(r.namespace() + "/" + r.name(), r);
	}
}
