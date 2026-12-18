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
package org.eclipse.fennec.camel.qvto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.fennec.demo.addressbook.AddressBookFactory;
import org.eclipse.fennec.demo.addressbook.AddressBookPackage;
import org.eclipse.fennec.demo.addressbook.Contact;
import org.eclipse.fennec.demo.addressbook.ContactType;
import org.eclipse.fennec.demo.addressbook.Person;
import org.eclipse.fennec.demo.contact.Card;
import org.eclipse.fennec.demo.contact.ContactPackage;
import org.eclipse.fennec.demo.contact.Kind;
import org.eclipse.fennec.m2x.ocl.api.OclConfiguration;
import org.eclipse.fennec.m2x.ocl.parser.OclParserSupport;
import org.eclipse.fennec.m2x.qvto.api.QvtoConfiguration;
import org.eclipse.fennec.m2x.qvto.engine.QvtoEngines;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The component qvto in a plain Camel context: an addressbook person becomes a contact card
 * (examples/Person2Card.qvto of the contact demo model).
 */
class QvtoTest {

	private CamelContext context;

	static Person person(String first, String last) {
		Person p = AddressBookFactory.eINSTANCE.createPerson();
		p.setFirstName(first);
		p.setLastName(last);
		Contact mail = AddressBookFactory.eINSTANCE.createContact();
		mail.setType(ContactType.EMAIL);
		mail.setValue(first.toLowerCase() + "@example.org");
		Contact mobile = AddressBookFactory.eINSTANCE.createContact();
		mobile.setType(ContactType.MOBILE);
		mobile.setValue("+49 170 1234567");
		p.getContacts().addAll(List.of(mail, mobile));
		return p;
	}

	@BeforeEach
	void start() throws Exception {
		context = new DefaultCamelContext();
		context.addComponent(QvtoComponent.SCHEME, new QvtoComponent(EngineSource.of(() -> QvtoEngines.create(
				QvtoConfiguration.builder(OclConfiguration.builder(new OclParserSupport()).build())
						.registerPackage(AddressBookPackage.eINSTANCE).registerPackage(ContactPackage.eINSTANCE).build()))));
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("direct:card").to("qvto:Person2Card?source=classpath:examples/Person2Card.qvto");
			}
		});
		context.start();
	}

	@AfterEach
	void stop() throws Exception {
		context.close();
	}

	@Test
	void personBecomesCard() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Exchange exchange = producer.request("direct:card", e -> e.getMessage().setBody(person("Ada", "Lovelace")));
			Card card = assertInstanceOf(Card.class, exchange.getMessage().getBody(),
					() -> exchange.getMessage().getBody() + " " + exchange.getMessage().getHeader(QvtoEndpoint.DIAGNOSTICS));
			assertEquals("Ada", card.getGivenName());
			assertEquals("Lovelace", card.getFamilyName());
			assertEquals("Ada Lovelace", card.getFormattedName());
			assertEquals(1, card.getEmails().size());
			assertEquals("ada@example.org", card.getEmails().get(0).getAddress());
			assertEquals(1, card.getPhones().size());
			assertEquals(Kind.MOBILE, card.getPhones().get(0).getKind());
		}
	}

	@Test
	void notAnEObject() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			assertThrows(CamelExecutionException.class, () -> producer.requestBody("direct:card", "Ada"));
		}
	}
}
