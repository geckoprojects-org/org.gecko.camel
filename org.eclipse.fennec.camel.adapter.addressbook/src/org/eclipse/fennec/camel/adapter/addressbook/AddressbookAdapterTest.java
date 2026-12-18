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
package org.eclipse.fennec.camel.adapter.addressbook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.apache.camel.CamelContext;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.support.DefaultExchange;
import org.eclipse.fennec.demo.addressbook.AddressBookFactory;
import org.eclipse.fennec.demo.addressbook.AddressBookPackage;
import org.eclipse.fennec.demo.addressbook.Person;
import org.eclipse.fennec.emf.osgi.ResourceSetFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;

/**
 * Release gate of the addressbook model: Fennec EMF OSGi knows the model (the resource set factory
 * carries its nsURI, which is what the flow executor waits for), and a person goes through the emf
 * data format and back as an instance of the generated class.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class AddressbookAdapterTest {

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
	void modelKnownToTheResourceSetFactory(
			@InjectService(filter = "(emf.nsURI=" + AddressBookPackage.eNS_URI + ")") ResourceSetFactory factory) {
		assertNotNull(factory.createResourceSet().getPackageRegistry().getEPackage(AddressBookPackage.eNS_URI));
	}

	@Test
	void personThroughTheEmfDataFormat(
			@InjectService(filter = "(emf.nsURI=" + AddressBookPackage.eNS_URI + ")") ResourceSetFactory factory)
			throws Exception {
		DataFormat emf = context.createDataFormat("emf");
		emf.getClass().getMethod("setFormat", String.class).invoke(emf, "binary");
		emf.getClass().getMethod("setNsURI", String.class).invoke(emf, AddressBookPackage.eNS_URI);

		Person person = AddressBookFactory.eINSTANCE.createPerson();
		person.setFirstName("Emil");
		person.setLastName("Tester");
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		emf.marshal(new DefaultExchange(context), person, out);
		Object back = emf.unmarshal(new DefaultExchange(context), new ByteArrayInputStream(out.toByteArray()));
		Person copy = assertInstanceOf(Person.class, back);
		assertEquals("Emil", copy.getFirstName());
		assertEquals("Tester", copy.getLastName());
	}
}
