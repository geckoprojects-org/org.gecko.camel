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
package org.eclipse.fennec.camel.adapter.m2t;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.eclipse.fennec.demo.contact.Card;
import org.eclipse.fennec.demo.contact.ContactFactory;
import org.eclipse.fennec.demo.contact.ContactPackage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of m2t: Camel finds the component through its resolver service, the M2T engine of M2X
 * generates from models Fennec EMF OSGi knows (contact card to vCard).
 */
@ExtendWith(BundleContextExtension.class)
class M2tAdapterTest {

	private CamelContext context;

	@BeforeEach
	void createContext(@InjectBundleContext BundleContext bundleContext) throws Exception {
		context = new OsgiDefaultCamelContext(bundleContext);
		Properties properties = new Properties();
		properties.setProperty("vcard", example("vcard.mtl"));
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

	@Test
	void cardBecomesVCard() throws Exception {
		Card card = ContactFactory.eINSTANCE.createCard();
		card.setGivenName("Ada");
		card.setFamilyName("Lovelace");
		card.setFormattedName("Ada Lovelace");
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			String vcard = producer.requestBody("m2t:vcard?nsURI=" + ContactPackage.eNS_URI, card, String.class);
			assertTrue(vcard.startsWith("BEGIN:VCARD"), vcard);
			assertTrue(vcard.contains("N:Lovelace;Ada;;;"), vcard);
		}
	}
}
