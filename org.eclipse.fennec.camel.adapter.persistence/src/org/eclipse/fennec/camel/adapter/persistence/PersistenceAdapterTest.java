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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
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
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Release gate of emf-repo: the repository chain of Eclipse Fennec Persistence configured as a
 * runtime would (H2 data source, mapping derived from the contact model, persistence unit, JPA
 * repository), and contact cards stored, counted and loaded back through Camel.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class PersistenceAdapterTest {

	static final String CT = ContactPackage.eNS_URI;
	static final String ENDPOINT = "emf-repo:cards?eClass=Card&nsURI=" + CT;

	private CamelContext context;
	private final List<Configuration> configurations = new ArrayList<>();

	@BeforeEach
	void configureRepository(@InjectBundleContext BundleContext bundleContext,
			@InjectService ConfigurationAdmin configurationAdmin) throws Exception {
		Path database = Files.createTempDirectory("emf-repo-gate").resolve("cards");
		configure(configurationAdmin, "daanse.jdbc.datasource.h2.DataSource", "identifier", database.toString());
		Dictionary<String, Object> mapping = new Hashtable<>();
		mapping.put("fennec.jpa.eorm.model.target", "(emf.nsURI=" + CT + ")");
		mapping.put("fennec.jpa.eorm.eClasses", new String[] { "Card", "Email", "Phone" });
		mapping.put("fennec.jpa.eorm.mappingName", "cards");
		configure(configurationAdmin, "fennec.jpa.EORMMappingService", mapping);
		Dictionary<String, Object> unit = new Hashtable<>();
		unit.put("fennec.jpa.persistenceUnitName", "cards");
		unit.put("fennec.jpa.mapping.target", "(fennec.jpa.eorm.mapping=cards)");
		unit.put("fennec.jpa.ext.eclipselink.ddl-generation", "create-or-extend-tables");
		configure(configurationAdmin, "fennec.jpa.EMPersistenceUnit", unit);
		Dictionary<String, Object> repository = new Hashtable<>();
		repository.put("repositoryId", "cards");
		repository.put("unit.target", "(osgi.unit.name=cards)");
		configure(configurationAdmin, "fennec.repository.jpa", repository);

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

	private void configure(ConfigurationAdmin configurationAdmin, String factoryPid, String key, String value) throws Exception {
		Dictionary<String, Object> properties = new Hashtable<>();
		properties.put(key, value);
		configure(configurationAdmin, factoryPid, properties);
	}

	private void configure(ConfigurationAdmin configurationAdmin, String factoryPid, Dictionary<String, Object> properties)
			throws Exception {
		Configuration configuration = configurationAdmin.getFactoryConfiguration(factoryPid, "gate", "?");
		configuration.update(properties);
		configurations.add(configuration);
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
