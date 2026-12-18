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
package org.eclipse.fennec.camel.adapter.contact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.apache.camel.CamelContext;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.support.DefaultExchange;
import org.eclipse.fennec.demo.contact.Card;
import org.eclipse.fennec.demo.contact.ContactFactory;
import org.eclipse.fennec.demo.contact.ContactPackage;
import org.eclipse.fennec.emf.osgi.ResourceSetFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;

/**
 * Release gate of the contact model: Fennec EMF OSGi knows the model, a card goes through the emf
 * data format and back, and the bundle carries the sources of the example flow.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class ContactAdapterTest {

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
	void cardThroughTheEmfDataFormat(
			@InjectService(filter = "(emf.nsURI=" + ContactPackage.eNS_URI + ")") ResourceSetFactory factory)
			throws Exception {
		assertNotNull(factory.createResourceSet().getPackageRegistry().getEPackage(ContactPackage.eNS_URI));
		DataFormat emf = context.createDataFormat("emf");
		emf.getClass().getMethod("setFormat", String.class).invoke(emf, "binary");
		emf.getClass().getMethod("setNsURI", String.class).invoke(emf, ContactPackage.eNS_URI);
		Card card = ContactFactory.eINSTANCE.createCard();
		card.setGivenName("Ada");
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		emf.marshal(new DefaultExchange(context), card, out);
		Card copy = assertInstanceOf(Card.class, emf.unmarshal(new DefaultExchange(context), new ByteArrayInputStream(out.toByteArray())));
		assertEquals("Ada", copy.getGivenName());
	}

	@Test
	void examplesInTheBundle() {
		for (String name : new String[] { "Person2Card.qvto", "card.ocl", "vcard.mtl" }) {
			assertNotNull(FrameworkUtil.getBundle(ContactPackage.class).getEntry("examples/" + name), name);
		}
	}
}
