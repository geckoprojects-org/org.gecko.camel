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
package org.eclipse.fennec.camel.adapter.ocl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.support.DefaultExchange;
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
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of ocl: Camel finds the language and the component through their resolver services,
 * the OCL engine of M2X runs on the models Fennec EMF OSGi knows (here the contact model).
 */
@ExtendWith(BundleContextExtension.class)
class OclAdapterTest {

	private CamelContext context;

	@BeforeEach
	void createContext(@InjectBundleContext BundleContext bundleContext) throws Exception {
		context = new OsgiDefaultCamelContext(bundleContext);
		Properties properties = new Properties();
		properties.setProperty("card-rules", example("card.ocl"));
		context.getPropertiesComponent().setInitialProperties(properties);
		context.start();
	}

	@AfterEach
	void closeContext() throws Exception {
		context.close();
	}

	/** A source of the example flow, from the contact model bundle (examples/). */
	static String example(String name) throws IOException {
		URL url = FrameworkUtil.getBundle(ContactPackage.class).getEntry("examples/" + name);
		assertNotNull(url, "examples/" + name + " not in the contact model bundle");
		try (InputStream in = url.openStream()) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	static Card card(String address) {
		Card card = ContactFactory.eINSTANCE.createCard();
		card.setGivenName("Ada");
		card.setFamilyName("Lovelace");
		Email email = ContactFactory.eINSTANCE.createEmail();
		email.setAddress(address);
		card.getEmails().add(email);
		return card;
	}

	@Test
	void language() {
		Exchange exchange = new DefaultExchange(context);
		exchange.getMessage().setBody(card("ada@example.org"));
		assertTrue(context.resolveLanguage("ocl").createPredicate("self.emails->size() = 1").matches(exchange));
		assertEquals("Lovelace", context.resolveLanguage("ocl").createExpression("self.familyName").evaluate(exchange, String.class));
	}

	@Test
	void validation() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			String uri = "ocl:card-rules?nsURI=" + ContactPackage.eNS_URI;
			Exchange valid = producer.request(uri, e -> e.getMessage().setBody(card("ada@example.org")));
			assertEquals(Boolean.TRUE, valid.getMessage().getHeader("CamelOclValid"), String.valueOf(valid.getMessage().getHeader("CamelOclDiagnostics")));
			Exchange invalid = producer.request(uri, e -> e.getMessage().setBody(card("ada")));
			assertFalse(invalid.getMessage().getHeader("CamelOclValid", Boolean.class));
			assertEquals(1, invalid.getMessage().getHeader("CamelOclDiagnostics", List.class).size());
		}
	}
}
