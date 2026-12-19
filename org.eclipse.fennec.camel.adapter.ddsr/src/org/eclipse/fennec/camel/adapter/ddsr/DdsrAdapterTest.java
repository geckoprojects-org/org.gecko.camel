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
package org.eclipse.fennec.camel.adapter.ddsr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.apache.camel.util.json.JsonObject;
import org.apache.camel.util.json.Jsoner;
import org.eclipse.fennec.services.ServiceInterface;
import org.eclipse.fennec.services.client.DdsrServiceException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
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
 * Release gate of ddsr: against a DDSR broker in Podman (started by the build on localhost:28887;
 * without it the test is skipped). The DDSR client of the runtime is configured from the runtime
 * template templates/rest.json, Camel finds the
 * component through its resolver service, and a route calls an operation the broker publishes about
 * itself (BrokerCatalog/getCatalogEntry): the contract comes back as model object; an unknown name
 * fails with the broker's declared error.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class DdsrAdapterTest {

	/** An operation the broker publishes about itself: one contract by name. */
	static final String CONTRACT = "ddsr:BrokerCatalog/getCatalogEntry?arg.name=${body}";

	static final String BROKER = System.getProperty("ddsr.gate.url", "http://localhost:28887/ddsr/rest");

	private final List<Configuration> configurations = new ArrayList<>();
	private CamelContext context;
	private ProducerTemplate template;

	@BeforeEach
	void start(@InjectBundleContext BundleContext bundleContext, @InjectService ConfigurationAdmin configurationAdmin)
			throws Exception {
		Assumptions.assumeTrue(brokerAnswers(), "No DDSR broker at " + BROKER + " (Podman?): the ddsr gate is skipped");
		// the runtime template of the adapter, as the resolver puts it into a feature
		JsonObject runtime = runtimeTemplate(bundleContext);
		for (Map.Entry<String, Object> c : ((JsonObject) runtime.get("configurations")).entrySet()) {
			Dictionary<String, Object> properties = new Hashtable<>();
			((JsonObject) c.getValue()).forEach((key, value) -> properties.put(key,
					value instanceof String text ? text.replace("${ddsr.url}", BROKER) : value));
			configure(configurationAdmin, c.getKey(), properties);
		}

		ServiceTracker<ComponentResolver, ComponentResolver> resolver = new ServiceTracker<>(bundleContext,
				FrameworkUtil.createFilter("(&(objectClass=" + ComponentResolver.class.getName() + ")(component=ddsr))"), null);
		resolver.open();
		try {
			assertNotNull(resolver.waitForService(TimeUnit.SECONDS.toMillis(30)),
					"no ComponentResolver (component=ddsr): the DDSR client did not come up");
		} finally {
			resolver.close();
		}

		context = new OsgiDefaultCamelContext(bundleContext);
		context.start();
		template = context.createProducerTemplate();
	}

	private static JsonObject runtimeTemplate(BundleContext bundleContext) throws Exception {
		URL url = bundleContext.getBundle().getEntry("templates/rest.json");
		assertNotNull(url, "templates/rest.json not in the test bundle");
		try (InputStream in = url.openStream()) {
			return (JsonObject) Jsoner.deserialize(new String(in.readAllBytes(), StandardCharsets.UTF_8));
		}
	}

	private void configure(ConfigurationAdmin admin, String pid, Dictionary<String, Object> properties) throws IOException {
		Configuration configuration = admin.getConfiguration(pid, "?");
		configuration.update(properties);
		configurations.add(configuration);
	}

	private static boolean brokerAnswers() {
		try {
			HttpResponse<Void> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build().send(
					HttpRequest.newBuilder(URI.create(BROKER + "/catalog")).timeout(Duration.ofSeconds(5)).build(),
					HttpResponse.BodyHandlers.discarding());
			return response.statusCode() == 200;
		} catch (IOException e) {
			return false;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}

	@AfterEach
	void stop() throws Exception {
		if (context != null) {
			context.close();
		}
		for (Configuration c : configurations) {
			c.delete();
		}
	}

	@Test
	void callsAnOperationByItsContract() {
		Exchange out = template.request(CONTRACT, e -> e.getMessage().setBody("BrokerCatalog"));
		assertNull(out.getException());
		ServiceInterface contract = assertInstanceOf(ServiceInterface.class, out.getMessage().getBody());
		assertEquals("BrokerCatalog", contract.getName());
		assertNotNull(out.getMessage().getHeader("CamelDdsrReference"), "the reference that was called");
	}

	@Test
	void aDeclaredErrorOfTheService() {
		Exchange out = template.request(CONTRACT, e -> e.getMessage().setBody("NoSuchContract"));
		DdsrServiceException failed = assertInstanceOf(DdsrServiceException.class, out.getException());
		assertEquals(failed.status(), out.getMessage().getHeader("CamelDdsrStatus"));
		assertNotNull(out.getMessage().getHeader("CamelDdsrError"), "the name of the declared error: " + failed.getMessage());
	}
}
