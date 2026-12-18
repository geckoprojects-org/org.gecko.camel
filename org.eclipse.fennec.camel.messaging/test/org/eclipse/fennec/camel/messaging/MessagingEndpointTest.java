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
package org.eclipse.fennec.camel.messaging;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.gecko.messaging.api.Message;
import org.gecko.messaging.api.MessageContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The component messaging in a plain Camel context against an in-memory stand-in of one instance.
 */
class MessagingEndpointTest {

	record Context(String getChannel, String getContentType, String getCorrelationId, Map<String, Object> getHeaders)
			implements MessageContext {
		@Override
		public String getChannelExtension() {
			return null;
		}

		@Override
		public String getContentEncoding() {
			return null;
		}

		@Override
		public String getReplyToChannel() {
			return null;
		}

		@Override
		public Map<String, Object> getExtensions() {
			return Map.of();
		}
	}

	record Received(ByteBuffer payload, MessageContext getContext) implements Message {
	}

	/** One instance named demo: channel -> handlers; a publish to another target fails. */
	private final Map<String, List<Consumer<Message>>> channels = new ConcurrentHashMap<>();
	private CamelContext context;

	@BeforeEach
	void start() throws Exception {
		Messaging messaging = new Messaging() {
			@Override
			public void publish(String target, String channel, ByteBuffer payload, String contentType,
					Map<String, Object> headers) {
				if (target != null && !"demo".equals(target)) {
					throw new IllegalStateException("No messaging instance " + target);
				}
				Message message = new Received(payload, new Context(channel, contentType, "c-1", headers));
				channels.getOrDefault(channel, List.of()).forEach(h -> h.accept(message));
			}

			@Override
			public AutoCloseable subscribe(String target, String channel, Consumer<Message> handler) {
				channels.computeIfAbsent(channel, c -> new CopyOnWriteArrayList<>()).add(handler);
				return () -> channels.get(channel).remove(handler);
			}
		};
		context = new DefaultCamelContext();
		context.addComponent(MessagingComponent.SCHEME, new MessagingComponent(messaging));
	}

	@AfterEach
	void stop() throws Exception {
		context.close();
	}

	@Test
	void consumeTransformPublish() throws Exception {
		BlockingQueue<Exchange> out = new LinkedBlockingQueue<>();
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("messaging:in?target=demo").convertBodyTo(String.class).setBody(simple("got ${body} on ${header.CamelMessagingChannel}"))
						.to("messaging:out?target=demo");
				from("messaging:out?target=demo").process(out::add);
			}
		});
		context.start();
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			producer.sendBodyAndHeaders("messaging:in?target=demo", "hello".getBytes(StandardCharsets.UTF_8),
					Map.of("kind", "greeting", Exchange.CONTENT_TYPE, "text/plain", "CamelInternal", "dropped"));
		}
		Exchange received = out.poll(5, TimeUnit.SECONDS);
		assertArrayEquals("got hello on in".getBytes(StandardCharsets.UTF_8), received.getMessage().getBody(byte[].class));
		assertEquals("greeting", received.getMessage().getHeader("kind"), "message headers travel");
		assertEquals("out", received.getMessage().getHeader(MessagingEndpoint.CHANNEL));
		assertEquals("c-1", received.getMessage().getHeader(MessagingEndpoint.CORRELATION_ID));
	}

	@Test
	void overrideChannelOnce() throws Exception {
		BlockingQueue<Exchange> elsewhere = new LinkedBlockingQueue<>();
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("messaging:elsewhere").process(elsewhere::add);
			}
		});
		context.start();
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Exchange sent = producer.request("messaging:in", e -> {
				e.getMessage().setBody("x");
				e.getMessage().setHeader(MessagingEndpoint.OVERRIDE_CHANNEL, "elsewhere");
			});
			assertEquals(null, sent.getMessage().getHeader(MessagingEndpoint.OVERRIDE_CHANNEL), "used once");
		}
		assertEquals("elsewhere", elsewhere.poll(5, TimeUnit.SECONDS).getMessage().getHeader(MessagingEndpoint.CHANNEL));
	}

	@Test
	void onlySimpleNonCamelHeadersBecomeMessageHeaders() {
		Map<String, Object> headers = MessagingEndpoint.messageHeaders(Map.of("a", "x", "n", 1, "CamelFoo", "y",
				Exchange.CONTENT_TYPE, "text/plain", "o", new Object()));
		assertEquals(Map.of("a", "x", "n", 1), headers);
	}

	@Test
	void unknownInstanceFailsThePublish() throws Exception {
		context.start();
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			CamelExecutionException e = assertThrows(CamelExecutionException.class,
					() -> producer.sendBody("messaging:in?target=elsewhere", "x"));
			assertTrue(e.getCause().getMessage().contains("elsewhere"), e.getCause().getMessage());
		}
	}

	@Test
	void stoppingTheRouteEndsTheSubscription() throws Exception {
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("messaging:in").routeId("listen").setHeader("seen").constant(true);
			}
		});
		context.start();
		assertEquals(1, channels.get("in").size());
		context.getRouteController().stopRoute("listen");
		assertEquals(0, channels.get("in").size());
	}
}
