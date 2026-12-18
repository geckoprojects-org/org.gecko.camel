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
package org.eclipse.fennec.camel.flow.executor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Properties;
import java.util.stream.Collectors;

import org.apache.camel.CamelContext;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.ChoiceDefinition;
import org.apache.camel.model.FilterDefinition;
import org.apache.camel.model.ProcessorDefinition;
import org.apache.camel.model.RouteDefinition;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.support.PropertyBindingSupport;
import org.eclipse.fennec.camel.flow.Choice;
import org.eclipse.fennec.camel.flow.DataFormatRef;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Filter;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.Log;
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
 * Translates a flow into Camel routes (Java DSL). Plain Camel, no OSGi: the executor adds it to its
 * OsgiDefaultCamelContext, tests to a DefaultCamelContext.
 * <p>
 * The properties of the flow are placeholders ({{name}}) in URIs and expressions. A data format is
 * referenced by name; the properties of the reference are set on a data format of its own (property
 * placeholders resolved), so two steps can use the same data format differently.
 */
public class FlowRoutes extends RouteBuilder {

	private final Flow flow;

	public FlowRoutes(Flow flow) {
		this.flow = flow;
	}

	/**
	 * Sets up a context for the flow: named after the flow, its threads too (Camel takes the thread
	 * name pattern with the default name camel-N when the context is built), and the properties of
	 * the flow for the placeholders.
	 */
	public static void configure(CamelContext context, Flow flow) {
		context.getCamelContextExtension().setName(flow.getId());
		context.getExecutorServiceManager().setThreadNamePattern(threadNamePattern(flow));
		context.getPropertiesComponent().setInitialProperties(properties(flow));
	}

	/**
	 * The name pattern of the threads of a flow: flow id and version, then what the thread does.
	 */
	public static String threadNamePattern(Flow flow) {
		return "Flow " + flow.getId() + " " + flow.getVersion() + " ##counter# - #name#";
	}

	/**
	 * The properties of the flow, for the properties component of the context.
	 */
	public static Properties properties(Flow flow) {
		Properties result = new Properties();
		for (Property p : flow.getProperties()) {
			if (p.getValue() != null) {
				result.setProperty(p.getName(), p.getValue());
			}
		}
		return result;
	}

	/**
	 * The Camel URI of an endpoint: scheme:path?name=value&amp;...
	 */
	public static String uri(Endpoint endpoint) {
		StringBuilder uri = new StringBuilder(endpoint.getScheme()).append(':');
		if (endpoint.getPath() != null) {
			uri.append(endpoint.getPath());
		}
		String query = endpoint.getParameters().stream()
				.map(p -> p.getName() + "=" + (p.getValue() == null ? "" : p.getValue()))
				.collect(Collectors.joining("&"));
		if (!query.isEmpty()) {
			uri.append('?').append(query);
		}
		return uri.toString();
	}

	@Override
	public void configure() {
		for (Route route : flow.getRoutes()) {
			RouteDefinition definition = from(uri(route.getFrom())).routeId(flow.getId() + "." + route.getId());
			if (route.getDescription() != null) {
				definition.routeDescription(route.getDescription());
			}
			steps(definition, route.getSteps());
		}
	}

	private DataFormat dataFormat(CamelContext context, DataFormatRef ref) {
		DataFormat dataFormat = context.createDataFormat(ref.getName());
		if (dataFormat == null) {
			throw new IllegalArgumentException("No data format " + ref.getName());
		}
		Map<String, Object> properties = new LinkedHashMap<>();
		for (Property p : ref.getProperties()) {
			properties.put(p.getName(), p.getValue() == null ? null : context.resolvePropertyPlaceholders(p.getValue()));
		}
		PropertyBindingSupport.build().withCamelContext(context).withTarget(dataFormat).withProperties(properties)
				.withMandatory(true).withRemoveParameters(false).bind();
		return dataFormat;
	}

	private void steps(ProcessorDefinition<?> target, List<Step> steps) {
		for (Step step : steps) {
			step(target, step);
		}
	}

	private void step(ProcessorDefinition<?> target, Step step) {
		if (step instanceof To to) {
			target.to(uri(to.getEndpoint()));
		} else if (step instanceof SetBody setBody) {
			Expression e = setBody.getExpression();
			target.setBody().language(e.getLanguage(), e.getText());
		} else if (step instanceof SetHeader setHeader) {
			Expression e = setHeader.getExpression();
			target.setHeader(setHeader.getName()).language(e.getLanguage(), e.getText());
		} else if (step instanceof Log log) {
			String level = log.getLevel() == null ? "INFO" : log.getLevel().toUpperCase(Locale.ROOT);
			target.log(LoggingLevel.valueOf(level), log.getMessage());
		} else if (step instanceof Filter filter) {
			Expression p = filter.getPredicate();
			FilterDefinition definition = target.filter().language(p.getLanguage(), p.getText());
			steps(definition, filter.getSteps());
			definition.end();
		} else if (step instanceof Choice choice) {
			ChoiceDefinition definition = target.choice();
			for (When when : choice.getWhens()) {
				Expression p = when.getPredicate();
				definition.when().language(p.getLanguage(), p.getText());
				steps(definition, when.getSteps());
			}
			if (!choice.getOtherwise().isEmpty()) {
				definition.otherwise();
				steps(definition, choice.getOtherwise());
			}
			definition.end();
		} else if (step instanceof Marshal marshal) {
			DataFormatRef ref = marshal.getDataFormat();
			if (ref.getProperties().isEmpty()) {
				target.marshal(ref.getName());
			} else {
				target.marshal(dataFormat(getContext(), ref));
			}
		} else if (step instanceof Unmarshal unmarshal) {
			DataFormatRef ref = unmarshal.getDataFormat();
			if (ref.getProperties().isEmpty()) {
				target.unmarshal(ref.getName());
			} else {
				target.unmarshal(dataFormat(getContext(), ref));
			}
		} else {
			throw new IllegalArgumentException("Step not supported: " + step.eClass().getName());
		}
		if (step.getId() != null) {
			// the node just added: the last output of the route, or of the current when/otherwise
			List<ProcessorDefinition<?>> outputs = target.getOutputs();
			outputs.get(outputs.size() - 1).setId(step.getId());
		}
	}
}
