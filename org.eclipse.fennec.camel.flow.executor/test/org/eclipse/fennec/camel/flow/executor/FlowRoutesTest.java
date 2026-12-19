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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.fennec.camel.flow.Choice;
import org.eclipse.fennec.camel.flow.DataFormatRef;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Filter;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowFactory;
import org.eclipse.fennec.camel.flow.Log;
import org.eclipse.fennec.camel.flow.Marshal;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.SetBody;
import org.eclipse.fennec.camel.flow.SetHeader;
import org.eclipse.fennec.camel.flow.To;
import org.eclipse.fennec.camel.flow.Unmarshal;
import org.eclipse.fennec.camel.flow.When;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.junit.jupiter.api.Test;

/**
 * The translation of a flow into Camel routes, on a plain Camel context.
 */
class FlowRoutesTest {

	private static final FlowFactory F = FlowFactory.eINSTANCE;

	/**
	 * direct:in -> setHeader(kind) -> filter(not 'drop') -> choice(kind) -> setBody -> direct:out
	 */
	private static Flow flow() {
		Flow flow = F.createFlow();
		flow.setId("sorter");
		flow.setVersion("1.0.0");
		flow.getProperties().add(property("prefix", "sorted"));

		Route route = F.createRoute();
		route.setId("sort");
		route.setFrom(endpoint("direct", "in"));

		SetHeader kind = F.createSetHeader();
		kind.setName("kind");
		kind.setExpression(expression("simple", "${header.type}"));
		route.getSteps().add(kind);

		Log log = F.createLog();
		log.setMessage("received ${body}");
		log.setLevel("debug");
		route.getSteps().add(log);

		Filter filter = F.createFilter();
		filter.setId("no-drops");
		filter.setPredicate(expression("simple", "${header.kind} != 'drop'"));
		Choice choice = F.createChoice();
		When fruit = F.createWhen();
		fruit.setPredicate(expression("simple", "${header.kind} == 'fruit'"));
		fruit.getSteps().add(setBody("{{prefix}} fruit ${body}"));
		choice.getWhens().add(fruit);
		choice.getOtherwise().add(setBody("{{prefix}} other ${body}"));
		filter.getSteps().add(choice);
		To out = F.createTo();
		out.setEndpoint(endpoint("direct", "out"));
		filter.getSteps().add(out);
		route.getSteps().add(filter);

		flow.getRoutes().add(route);
		return flow;
	}

	private static SetBody setBody(String text) {
		SetBody setBody = F.createSetBody();
		setBody.setExpression(expression("simple", text));
		return setBody;
	}

	private static Endpoint endpoint(String scheme, String path) {
		Endpoint e = F.createEndpoint();
		e.setScheme(scheme);
		e.setPath(path);
		return e;
	}

	private static Expression expression(String language, String text) {
		Expression e = F.createExpression();
		e.setLanguage(language);
		e.setText(text);
		return e;
	}

	private static Property property(String name, String value) {
		Property p = F.createProperty();
		p.setName(name);
		p.setValue(value);
		return p;
	}

	/**
	 * The threads that run the routes of a flow carry the flow's id and version.
	 */
	@Test
	void threadsNamedAfterTheFlow() throws Exception {
		Flow flow = F.createFlow();
		flow.setId("ticker");
		flow.setVersion("2.1.0");
		Route route = F.createRoute();
		route.setId("tick");
		Endpoint timer = endpoint("timer", "tick");
		timer.getParameters().add(property("repeatCount", "1"));
		route.setFrom(timer);
		To out = F.createTo();
		out.setEndpoint(endpoint("direct", "out"));
		route.getSteps().add(out);
		flow.getRoutes().add(route);

		CompletableFuture<String> thread = new CompletableFuture<>();
		try (CamelContext context = new DefaultCamelContext()) {
			FlowRoutes.configure(context, flow);
			context.addRoutes(new FlowRoutes(flow));
			context.addRoutes(new RouteBuilder() {
				@Override
				public void configure() {
					from("direct:out").process(e -> thread.complete(Thread.currentThread().getName()));
				}
			});
			context.start();
			assertEquals("ticker", context.getName());
			// the counter runs over all contexts of the JVM
			String name = thread.get(10, TimeUnit.SECONDS);
			assertTrue(name.matches("Flow ticker 2\\.1\\.0 #\\d+ - timer://tick"), name);
		}
	}

	@Test
	void uriWithParameters() {
		Endpoint e = endpoint("kafka", "ticks");
		e.getParameters().add(property("brokers", "{{kafka.brokers}}"));
		e.getParameters().add(property("compressionCodec", "zstd"));
		assertEquals("kafka:ticks?brokers={{kafka.brokers}}&compressionCodec=zstd", FlowRoutes.uri(e));
	}

	@Test
	void runsTheFlowInTheSyntaxOfAFeature() throws Exception {
		String xmi = FlowXmi.toFeatureXmi(flow());
		assertFalse(xmi.contains("${"), "no placeholder for the variable substitution of a launcher");
		assertTrue(xmi.contains("$simple{header.type}"));
		runsTheSorter(FlowXmi.fromXmi(xmi));
	}

	@Test
	void runsTheFlowAfterAnXmiRoundTrip() throws Exception {
		runsTheSorter(FlowXmi.fromXmi(FlowXmi.toXmi(flow())));
	}

	private static void runsTheSorter(Flow flow) throws Exception {
		List<String> received = new CopyOnWriteArrayList<>();
		try (CamelContext context = new DefaultCamelContext()) {
			FlowRoutes.configure(context, flow);
			context.addRoutes(new FlowRoutes(flow));
			context.addRoutes(new RouteBuilder() {
				@Override
				public void configure() {
					from("direct:out").process(e -> received.add(e.getMessage().getBody(String.class)));
				}
			});
			context.start();
			assertEquals("sorter.sort", context.getRoutes().get(0).getRouteId());
			try (ProducerTemplate producer = context.createProducerTemplate()) {
				producer.sendBodyAndHeader("direct:in", "apple", "type", "fruit");
				producer.sendBodyAndHeader("direct:in", "stone", "type", "drop");
				producer.sendBodyAndHeader("direct:in", "leek", "type", "veg");
			}
		}
		assertEquals(List.of("sorted fruit apple", "sorted other leek"), received);
	}

	private static DataFormatRef dataFormat(String name, Property... properties) {
		DataFormatRef ref = F.createDataFormatRef();
		ref.setName(name);
		ref.getProperties().addAll(List.of(properties));
		return ref;
	}

	/**
	 * The properties of a data format reference reach the data format, with placeholders resolved,
	 * and every step gets a data format of its own.
	 */
	@Test
	void dataFormatPropertiesPerStep() throws Exception {
		Flow flow = F.createFlow();
		flow.setId("affix");
		flow.setVersion("1.0.0");
		flow.getProperties().add(property("outer", "b-"));
		Route route = F.createRoute();
		route.setId("wrap");
		route.setFrom(endpoint("direct", "in"));
		Marshal inner = F.createMarshal();
		inner.setDataFormat(dataFormat("affix", property("prefix", "a-")));
		Marshal outer = F.createMarshal();
		outer.setDataFormat(dataFormat("affix", property("prefix", "{{outer}}")));
		Unmarshal strip = F.createUnmarshal();
		strip.setDataFormat(dataFormat("affix", property("prefix", "b-")));
		To out = F.createTo();
		out.setEndpoint(endpoint("direct", "out"));
		route.getSteps().addAll(List.of(inner, outer, strip, out));
		flow.getRoutes().add(route);

		List<String> received = new CopyOnWriteArrayList<>();
		try (CamelContext context = new DefaultCamelContext()) {
			FlowRoutes.configure(context, flow);
			context.addRoutes(new FlowRoutes(FlowXmi.fromXmi(FlowXmi.toXmi(flow))));
			context.addRoutes(new RouteBuilder() {
				@Override
				public void configure() {
					from("direct:out").process(e -> received.add(e.getMessage().getBody(String.class)));
				}
			});
			context.start();
			try (ProducerTemplate producer = context.createProducerTemplate()) {
				producer.sendBody("direct:in", "x");
			}
		}
		assertEquals(List.of("a-x"), received);
	}
}
