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
package org.eclipse.fennec.camel.m2t;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.fennec.demo.contact.Card;
import org.eclipse.fennec.demo.contact.ContactFactory;
import org.eclipse.fennec.demo.contact.ContactPackage;
import org.eclipse.fennec.demo.contact.Email;
import org.eclipse.fennec.demo.contact.Kind;
import org.eclipse.fennec.demo.contact.Phone;
import org.eclipse.fennec.m2x.m2t.api.M2tConfiguration;
import org.eclipse.fennec.m2x.m2t.engine.M2tEngines;
import org.eclipse.fennec.m2x.ocl.api.OclConfiguration;
import org.eclipse.fennec.m2x.ocl.parser.OclParserSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The component m2t in a plain Camel context: a contact card becomes a vCard
 * (examples/vcard.mtl of the contact demo model).
 */
class M2tTest {

	private CamelContext context;

	@BeforeEach
	void start() throws Exception {
		context = new DefaultCamelContext();
		context.addComponent(M2tComponent.SCHEME, new M2tComponent(EngineSource.of(() -> M2tEngines.create(
				M2tConfiguration.builder(OclConfiguration.builder(new OclParserSupport()).build())
						.registerPackage(ContactPackage.eINSTANCE).build()))));
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("direct:vcard").to("m2t:vcard?source=classpath:examples/vcard.mtl");
			}
		});
		context.start();
	}

	@AfterEach
	void stop() throws Exception {
		context.close();
	}

	@Test
	void cardBecomesVCard() throws Exception {
		Card card = ContactFactory.eINSTANCE.createCard();
		card.setGivenName("Ada");
		card.setFamilyName("Lovelace");
		card.setFormattedName("Ada Lovelace");
		Email email = ContactFactory.eINSTANCE.createEmail();
		email.setAddress("ada@example.org");
		card.getEmails().add(email);
		Phone phone = ContactFactory.eINSTANCE.createPhone();
		phone.setNumber("+49 170 1234567");
		phone.setKind(Kind.MOBILE);
		card.getPhones().add(phone);
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			String vcard = producer.requestBody("direct:vcard", card, String.class);
			assertEquals("""
					BEGIN:VCARD
					VERSION:3.0
					FN:Ada Lovelace
					N:Lovelace;Ada;;;
					EMAIL;TYPE=HOME:ada@example.org
					TEL;TYPE=CELL:+49 170 1234567
					END:VCARD""", vcard);
		}
	}
}
