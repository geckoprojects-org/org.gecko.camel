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
package org.eclipse.fennec.camel.adapter.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Dictionary;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.util.json.JsonObject;
import org.apache.camel.util.json.Jsoner;
import org.eclipse.fennec.demo.contact.Card;
import org.eclipse.fennec.demo.contact.ContactFactory;
import org.eclipse.fennec.demo.contact.ContactPackage;
import org.eclipse.fennec.demo.contact.Email;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceReference;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Release gate of emf-repo: the repository chain of Eclipse Fennec Persistence configured from the
 * runtime template of the adapter (templates/h2.json: H2 data source, mapping derived from the
 * model of the endpoint, persistence unit, JPA repository), the password read by the ConfigAdmin
 * interpolation plugin from the secrets directory, and contact cards stored, counted and loaded back
 * through Camel.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class PersistenceAdapterTest {

	static final String CT = ContactPackage.eNS_URI;
	static final String ENDPOINT = "emf-repo:cards?eClass=Card&nsURI=" + CT;
	static final String SECRETS_DIR = "org.apache.felix.configadmin.plugin.interpolation.secretsdir";
	static final String PASSWORD = "gate-secret";

	private CamelContext context;
	private final List<Configuration> configurations = new ArrayList<>();

	@BeforeEach
	void configureRepository(@InjectBundleContext BundleContext bundleContext,
			@InjectService ConfigurationAdmin configurationAdmin) throws Exception {
		Path database = Files.createTempDirectory("emf-repo-gate").resolve("cards");
		Path secrets = Path.of(bundleContext.getProperty(SECRETS_DIR));
		Files.createDirectories(secrets);
		Files.writeString(secrets.resolve("db.password"), PASSWORD);
		apply(configurationAdmin, template(bundleContext), Map.of("path", "cards", "nsURI", CT),
				Map.of("db.name", database.toString()));

		ServiceTracker<Object, Object> tracker = new ServiceTracker<>(bundleContext,
				FrameworkUtil.createFilter("(persistence.repository.id=cards)"), null);
		tracker.open();
		try {
			assertNotNull(tracker.waitForService(TimeUnit.SECONDS.toMillis(30)), "repository cards not registered");
		} finally {
			tracker.close();
		}
		context = new OsgiDefaultCamelContext(bundleContext);
		context.start();
	}

	private static JsonObject template(BundleContext bundleContext) throws Exception {
		URL url = bundleContext.getBundle().getEntry("templates/h2.json");
		assertNotNull(url, "templates/h2.json is in the gate bundle");
		try (InputStream in = url.openStream()) {
			return (JsonObject) Jsoner.deserialize(new String(in.readAllBytes(), StandardCharsets.UTF_8));
		}
	}

	/**
	 * Applies a runtime template as the resolver and the launcher do: @{name} from the endpoint,
	 * ${name} from the variables (defaults of the template otherwise); $[secret:name] is left to the
	 * interpolation plugin of ConfigAdmin.
	 */
	private void apply(ConfigurationAdmin configurationAdmin, JsonObject template, Map<String, String> endpoint,
			Map<String, String> values) throws Exception {
		Map<String, String> variables = new HashMap<>();
		JsonObject declared = (JsonObject) template.get("variables");
		declared.forEach((name, v) -> {
			Object def = ((JsonObject) v).get("default");
			if (def != null) {
				variables.put(name, def.toString());
			}
		});
		variables.putAll(values);
		JsonObject templateConfigurations = (JsonObject) template.get("configurations");
		for (Map.Entry<String, Object> c : templateConfigurations.entrySet()) {
			String pid = substitute(c.getKey(), endpoint, variables);
			Dictionary<String, Object> properties = new Hashtable<>();
			((JsonObject) c.getValue()).forEach((key, value) -> properties.put(key,
					value instanceof String text ? substitute(text, endpoint, variables) : value));
			String[] factory = pid.split("~", 2);
			Configuration configuration = configurationAdmin.getFactoryConfiguration(factory[0], factory[1], "?");
			configuration.update(properties);
			configurations.add(configuration);
		}
	}

	private static String substitute(String text, Map<String, String> endpoint, Map<String, String> variables) {
		String result = text;
		for (Map.Entry<String, String> e : endpoint.entrySet()) {
			result = result.replace("@{" + e.getKey() + "}", e.getValue());
		}
		for (Map.Entry<String, String> e : variables.entrySet()) {
			result = result.replace("${" + e.getKey() + "}", e.getValue());
		}
		return result;
	}

	@AfterEach
	void closeContext() throws Exception {
		if (context != null) {
			context.close();
		}
		for (Configuration configuration : configurations) {
			configuration.delete();
		}
	}

	@Test
	void theSecretComesFromTheSecretsDirectory(@InjectBundleContext BundleContext bundleContext,
			@InjectService ConfigurationAdmin configurationAdmin) throws Exception {
		Configuration dataSource = configurationAdmin.getFactoryConfiguration("daanse.jdbc.datasource.h2.DataSource", "cards", "?");
		assertEquals("$[secret:db.password]", dataSource.getProperties().get(".password"), "the configuration keeps the reference");
		ServiceReference<?> reference = bundleContext.getServiceReference("javax.sql.DataSource");
		assertNotNull(reference, "the data source is registered");
		assertEquals(PASSWORD, dataSource.getProcessedProperties(reference).get(".password"),
				"the interpolation plugin reads the secret");
	}

	@Test
	void cardsThroughTheRepository() throws Exception {
		Card card = ContactFactory.eINSTANCE.createCard();
		card.setGivenName("Ada");
		card.setFamilyName("Lovelace");
		card.setFormattedName("Ada Lovelace");
		Email email = ContactFactory.eINSTANCE.createEmail();
		email.setAddress("ada@example.org");
		card.getEmails().add(email);
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Card saved = assertInstanceOf(Card.class, producer.requestBody(ENDPOINT + "&operation=save", card));
			assertNotNull(saved.getId(), "the repository assigns the id");
			assertEquals(1L, producer.requestBody(ENDPOINT + "&operation=count", null, Long.class));
			Card loaded = assertInstanceOf(Card.class,
					producer.requestBodyAndHeader(ENDPOINT + "&operation=get", null, "CamelEmfRepoId", saved.getId()));
			assertEquals("Lovelace", loaded.getFamilyName());
			assertEquals("ada@example.org", loaded.getEmails().get(0).getAddress());
		}
	}
}
