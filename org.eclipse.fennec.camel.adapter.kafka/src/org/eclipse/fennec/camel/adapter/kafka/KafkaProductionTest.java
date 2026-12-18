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
package org.eclipse.fennec.camel.adapter.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Production test of the kafka adapter: produces with every compression codec to a real broker
 * (Redpanda, started in Podman by the build) and consumes the messages back through Camel. Skipped
 * with a message when no broker is reachable (no Podman, or -PnoRedpanda).
 */
@ExtendWith(BundleContextExtension.class)
class KafkaProductionTest {

	private static final String BROKERS_PROPERTY = "fennec.kafka.gate.brokers";
	private static final int MESSAGES = 20;

	private CamelContext context;
	private String brokers;

	@BeforeEach
	void createContext(@InjectBundleContext BundleContext bundleContext) {
		brokers = bundleContext.getProperty(BROKERS_PROPERTY);
		assumeTrue(brokers != null, "No broker configured (" + BROKERS_PROPERTY + "): production test skipped");
		assumeTrue(reachable(brokers), "Redpanda not reachable on " + brokers
				+ " (Podman missing, image not pulled or -PnoRedpanda, see the build log; start it with ./gradlew :org.eclipse.fennec.camel.adapter.kafka:redpandaStart): production test skipped");
		context = new OsgiDefaultCamelContext(bundleContext);
	}

	@AfterEach
	void closeContext() throws Exception {
		if (context != null) {
			context.close();
		}
	}

	@ParameterizedTest
	@ValueSource(strings = { "gzip", "snappy", "lz4", "zstd" })
	void producesAndConsumes(String codec) throws Exception {
		String topic = "gate-" + codec + "-" + System.nanoTime();
		BlockingQueue<String> received = new LinkedBlockingQueue<>();
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("kafka:" + topic + "?brokers=" + brokers + "&groupId=" + topic + "&autoOffsetReset=earliest")
						.routeId("consume-" + codec)
						.process(e -> received.add(e.getMessage().getBody(String.class)));
			}
		});
		context.start();

		List<String> sent = new ArrayList<>();
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			String uri = "kafka:" + topic + "?brokers=" + brokers + "&compressionCodec=" + codec + "&lingerMs=20";
			for (int i = 0; i < MESSAGES; i++) {
				String body = codec.toUpperCase(Locale.ROOT) + " message " + i + " " + "payload ".repeat(50);
				producer.sendBody(uri, body);
				sent.add(body);
			}
		}

		List<String> got = new ArrayList<>();
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(60);
		while (got.size() < MESSAGES && System.nanoTime() < deadline) {
			String message = received.poll(1, TimeUnit.SECONDS);
			if (message != null) {
				got.add(message);
			}
		}
		assertEquals(sent, got, codec + ": messages consumed back");
	}

	private static boolean reachable(String brokers) {
		String first = brokers.split(",")[0].trim();
		int colon = first.lastIndexOf(':');
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress(first.substring(0, colon), Integer.parseInt(first.substring(colon + 1))), 2000);
			return true;
		} catch (IOException | RuntimeException e) {
			return false;
		}
	}
}
