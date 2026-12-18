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
package org.eclipse.fennec.camel.ocl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Properties;

import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.impl.EPackageRegistryImpl;
import org.eclipse.fennec.demo.contact.Card;
import org.eclipse.fennec.demo.contact.ContactFactory;
import org.eclipse.fennec.demo.contact.ContactPackage;
import org.eclipse.fennec.demo.contact.Email;
import org.eclipse.fennec.m2x.ocl.api.OclEngine;
import org.eclipse.fennec.m2x.ocl.engine.OclEngines;
import org.eclipse.fennec.m2x.ocl.parser.OclParserSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Language and component ocl in a plain Camel context, on the contact model.
 */
class OclTest {

	static final String RULES = """
			package contact
			context Card
			inv named('A card needs a given and a family name'): not self.givenName.oclIsUndefined() and not self.familyName.oclIsUndefined()
			inv reachable('A card needs an e-mail address or a phone number'): self.emails->notEmpty() or self.phones->notEmpty()
			context Email
			inv wellFormed('An e-mail address needs a local part and a domain'): self.address.matches('[^@ ]+@[^@ ]+')
			endpackage
			""";

	private CamelContext context;

	static EngineSource<OclEngine> engines() {
		EPackage.Registry registry = new EPackageRegistryImpl();
		registry.put(ContactPackage.eNS_URI, ContactPackage.eINSTANCE);
		return EngineSource.of(() -> OclEngines.create(new OclParserSupport(registry)));
	}

	static Card card(String given, String family, String... emails) {
		Card card = ContactFactory.eINSTANCE.createCard();
		card.setGivenName(given);
		card.setFamilyName(family);
		for (String address : emails) {
			Email email = ContactFactory.eINSTANCE.createEmail();
			email.setAddress(address);
			card.getEmails().add(email);
		}
		return card;
	}

	@BeforeEach
	void start() throws Exception {
		context = new DefaultCamelContext();
		Properties properties = new Properties();
		properties.setProperty("card-rules", RULES);
		context.getPropertiesComponent().setInitialProperties(properties);
		context.addComponent(OclComponent.SCHEME, new OclComponent(engines()));
		context.getRegistry().bind(OclLanguage.NAME, new OclLanguage(engines()));
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("direct:validate").to("ocl:card-rules");
				from("direct:strict").to("ocl:strict?document=property:card-rules&failOnInvalid=true");
				from("direct:filter").filter().language(OclLanguage.NAME, "self.emails->size() > 1").setHeader("many").constant(true);
				from("direct:name").setBody().language(OclLanguage.NAME, "self.givenName.concat(' ').concat(self.familyName)");
			}
		});
		context.start();
	}

	@AfterEach
	void stop() throws Exception {
		context.close();
	}

	@Test
	void validCard() {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Exchange e = producer.request("direct:validate", x -> x.getMessage().setBody(card("Ada", "Lovelace", "ada@example.org")));
			assertEquals(Boolean.TRUE, e.getMessage().getHeader(OclEndpoint.VALID));
			assertEquals(List.of(), e.getMessage().getHeader(OclEndpoint.DIAGNOSTICS));
			assertInstanceOf(Card.class, e.getMessage().getBody(), "the body stays");
		} catch (Exception e) {
			throw new AssertionError(e);
		}
	}

	@Test
	void invalidCardIsReported() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Exchange e = producer.request("direct:validate", x -> x.getMessage().setBody(card("Ada", null, "not-an-address")));
			assertEquals(Boolean.FALSE, e.getMessage().getHeader(OclEndpoint.VALID));
			List<?> messages = e.getMessage().getHeader(OclEndpoint.DIAGNOSTICS, List.class);
			assertEquals(2, messages.size(), String.valueOf(messages));
			assertTrue(messages.stream().anyMatch(m -> m.toString().contains("given and a family name")), String.valueOf(messages));
			assertTrue(messages.stream().anyMatch(m -> m.toString().contains("local part and a domain")), String.valueOf(messages));
		}
	}

	@Test
	void failOnInvalid() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			CamelExecutionException e = assertThrows(CamelExecutionException.class,
					() -> producer.sendBody("direct:strict", card("Ada", "Lovelace")));
			OclValidationException cause = assertInstanceOf(OclValidationException.class, e.getCause());
			assertEquals(1, cause.getViolations().size(), cause.getViolations().toString());
			assertTrue(cause.getViolations().get(0).contains("e-mail address or a phone number"));
		}
	}

	@Test
	void languageAsPredicateAndExpression() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			assertEquals("Ada Lovelace", producer.requestBody("direct:name", card("Ada", "Lovelace"), String.class));
			Exchange one = producer.request("direct:filter", x -> x.getMessage().setBody(card("Ada", "Lovelace", "a@b.c")));
			assertFalse(one.getMessage().getHeader("many", false, Boolean.class));
			Exchange two = producer.request("direct:filter", x -> x.getMessage().setBody(card("Ada", "Lovelace", "a@b.c", "d@e.f")));
			assertTrue(two.getMessage().getHeader("many", false, Boolean.class));
		}
	}
}
