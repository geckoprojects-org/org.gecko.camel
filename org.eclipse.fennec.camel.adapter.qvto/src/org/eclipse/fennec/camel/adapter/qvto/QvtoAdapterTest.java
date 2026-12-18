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
package org.eclipse.fennec.camel.adapter.qvto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.eclipse.fennec.demo.addressbook.AddressBookFactory;
import org.eclipse.fennec.demo.addressbook.AddressBookPackage;
import org.eclipse.fennec.demo.addressbook.Contact;
import org.eclipse.fennec.demo.addressbook.ContactType;
import org.eclipse.fennec.demo.addressbook.Person;
import org.eclipse.fennec.demo.contact.Card;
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
 * Release gate of qvto: Camel finds the component through its resolver service, the QVT-O engine of
 * M2X transforms between models Fennec EMF OSGi knows (addressbook person to contact card).
 */
@ExtendWith(BundleContextExtension.class)
class QvtoAdapterTest {

	private CamelContext context;

	@BeforeEach
	void createContext(@InjectBundleContext BundleContext bundleContext) throws Exception {
		context = new OsgiDefaultCamelContext(bundleContext);
		Properties properties = new Properties();
		properties.setProperty("person2card", example("Person2Card.qvto"));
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
	void personBecomesCard() throws Exception {
		Person person = AddressBookFactory.eINSTANCE.createPerson();
		person.setFirstName("Grace");
		person.setLastName("Hopper");
		Contact mail = AddressBookFactory.eINSTANCE.createContact();
		mail.setType(ContactType.EMAIL);
		mail.setValue("grace@example.org");
		person.getContacts().add(mail);
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Exchange exchange = producer.request("qvto:Person2Card?source=property:person2card&nsURI="
					+ AddressBookPackage.eNS_URI + "," + ContactPackage.eNS_URI, e -> e.getMessage().setBody(person));
			Card card = assertInstanceOf(Card.class, exchange.getMessage().getBody(),
					() -> exchange.getException() + " " + exchange.getMessage().getBody());
			assertEquals("Grace Hopper", card.getFormattedName());
			assertEquals("grace@example.org", card.getEmails().get(0).getAddress());
		}
	}
}
