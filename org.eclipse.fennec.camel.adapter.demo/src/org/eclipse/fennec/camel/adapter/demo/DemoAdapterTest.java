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
package org.eclipse.fennec.camel.adapter.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.eclipse.fennec.demo.addressbook.Person;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of the demo component: Camel finds demo through its ComponentResolver service, and
 * demo:person makes addressbook persons.
 */
@ExtendWith(BundleContextExtension.class)
class DemoAdapterTest {

	private CamelContext context;

	@BeforeEach
	void createContext(@InjectBundleContext BundleContext bundleContext) throws Exception {
		context = new OsgiDefaultCamelContext(bundleContext);
		context.start();
	}

	@AfterEach
	void closeContext() throws Exception {
		context.close();
	}

	@Test
	void randomPerson() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Person person = assertInstanceOf(Person.class, producer.requestBody("demo:person", (Object) null));
			assertEquals(2, person.getContacts().size());
		}
	}
}
