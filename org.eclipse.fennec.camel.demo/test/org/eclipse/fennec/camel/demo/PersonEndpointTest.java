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
package org.eclipse.fennec.camel.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.fennec.demo.addressbook.ContactType;
import org.eclipse.fennec.demo.addressbook.Person;
import org.junit.jupiter.api.Test;

class PersonEndpointTest {

	@Test
	void randomPersons() throws Exception {
		try (CamelContext context = new DefaultCamelContext()) {
			context.addComponent(DemoComponent.SCHEME, new DemoComponent());
			context.start();
			try (ProducerTemplate producer = context.createProducerTemplate()) {
				Person valid = assertInstanceOf(Person.class, producer.requestBody("demo:person", (Object) null));
				assertTrue(PersonEndpoint.FIRST_NAMES.contains(valid.getFirstName()));
				assertEquals(2, valid.getContacts().size());
				assertTrue(valid.getContacts().stream().filter(c -> c.getType() == ContactType.EMAIL)
						.allMatch(c -> c.getValue().endsWith("@example.org")));
				Person broken = assertInstanceOf(Person.class, producer.requestBody("demo:person?invalidPercent=100", (Object) null));
				assertFalse(broken.getContacts().stream().filter(c -> c.getType() == ContactType.EMAIL)
						.anyMatch(c -> c.getValue().contains("@")));
			}
		}
	}
}
