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
package org.eclipse.fennec.camel.adapter.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.gecko.messaging.api.MessageContextBuilder;
import org.gecko.messaging.api.MessagePublisher;
import org.gecko.messaging.api.MessageSubscription;
import org.gecko.messaging.api.runtime.ConnectionState;
import org.gecko.messaging.api.runtime.MessageServiceRuntime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Release gate of messaging: Camel finds the component through its resolver service; a route consumes
 * a channel of an in-memory instance (Gecko Messaging), transforms and publishes on another; the
 * subscription follows the instance when its configuration goes and comes back.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class MessagingAdapterTest {

	private BundleContext bundleContext;
	private ConfigurationAdmin configurationAdmin;
	private Configuration instance;
	private CamelContext context;
	private final BlockingQueue<Exchange> out = new LinkedBlockingQueue<>();

	@BeforeEach
	void start(@InjectBundleContext BundleContext bundleContext, @InjectService ConfigurationAdmin configurationAdmin)
			throws Exception {
		this.bundleContext = bundleContext;
		this.configurationAdmin = configurationAdmin;
		configureInstance();
		context = new OsgiDefaultCamelContext(bundleContext);
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("messaging:in?target=gate").convertBodyTo(String.class).setBody(simple("${uppercase(${body})}"))
						.to("messaging:out?target=gate");
				from("messaging:out?target=gate").process(out::add);
			}
		});
		context.start();
	}

	private void configureInstance() throws Exception {
		instance = configurationAdmin.getFactoryConfiguration("org.gecko.messaging.memory", "gate", "?");
		Dictionary<String, Object> properties = new Hashtable<>();
		properties.put("osgi.messaging.name", "gate");
		instance.update(properties);
		// the instance registers its services one after the other: the consumer needs the subscription,
		// the producer the publisher and the context builder
		for (Class<?> type : new Class<?>[] { MessageSubscription.class, MessagePublisher.class, MessageContextBuilder.class }) {
			assertNotNull(await(type, true), "messaging instance gate without " + type.getSimpleName());
		}
		// the services come before the connection: publishing while CONNECTING fails
		assertTrue(awaitConnected(), "messaging instance gate not connected");
	}

	private boolean awaitConnected() throws Exception {
		MessageServiceRuntime runtime = (MessageServiceRuntime) await(MessageServiceRuntime.class, true);
		assertNotNull(runtime, "messaging instance gate without MessageServiceRuntime");
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
		while (System.nanoTime() < deadline) {
			if (runtime.getConnectionState() == ConnectionState.CONNECTED) {
				return true;
			}
			Thread.sleep(50);
		}
		return false;
	}

	private Object await(Class<?> type, boolean present) throws Exception {
		ServiceTracker<Object, Object> tracker = new ServiceTracker<>(bundleContext, FrameworkUtil.createFilter(
				"(&(objectClass=" + type.getName() + ")(osgi.messaging.name=gate))"), null);
		tracker.open();
		try {
			long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
			while (System.nanoTime() < deadline) {
				Object service = tracker.getService();
				if ((service != null) == present) {
					return service;
				}
				Thread.sleep(50);
			}
			return present ? null : tracker.getService();
		} finally {
			tracker.close();
		}
	}

	@AfterEach
	void stop() throws Exception {
		context.close();
		if (instance != null) {
			instance.delete();
		}
	}

	private String roundTrip(String text) throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			producer.sendBody("messaging:in?target=gate", text.getBytes(StandardCharsets.UTF_8));
		}
		Exchange received = out.poll(10, TimeUnit.SECONDS);
		assertNotNull(received, "nothing on channel out");
		return new String(received.getMessage().getBody(byte[].class), StandardCharsets.UTF_8);
	}

	@Test
	void consumeTransformPublish() throws Exception {
		assertEquals("HELLO", roundTrip("hello"));
	}

	@Test
	void subscriptionFollowsTheInstance() throws Exception {
		assertEquals("ONE", roundTrip("one"));
		instance.delete();
		instance = null;
		assertNull(await(MessageSubscription.class, false), "instance gate still there");
		configureInstance();
		assertEquals("TWO", roundTrip("two"));
	}
}
