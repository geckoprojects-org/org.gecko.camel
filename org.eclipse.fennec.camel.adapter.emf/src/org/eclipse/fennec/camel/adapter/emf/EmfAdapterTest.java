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
package org.eclipse.fennec.camel.adapter.emf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.apache.camel.CamelContext;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.support.DefaultExchange;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcoreFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of the emf adapter: Camel finds the data format emf through its DataFormatResolver
 * service and marshals with the resource set factory of Fennec EMF OSGi. The model is Ecore itself.
 */
@ExtendWith(BundleContextExtension.class)
class EmfAdapterTest {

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

	@ParameterizedTest
	@ValueSource(strings = { "xmi", "binary" })
	void roundTripThroughCamel(String format) throws Exception {
		DataFormat emf = context.createDataFormat("emf");
		assertNotNull(emf, "data format emf not found");
		emf.getClass().getMethod("setFormat", String.class).invoke(emf, format);

		EPackage model = EcoreFactory.eINSTANCE.createEPackage();
		model.setName("shop");
		model.setNsURI("http://example.org/shop");
		EClass order = EcoreFactory.eINSTANCE.createEClass();
		order.setName("Order");
		model.getEClassifiers().add(order);

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		emf.marshal(new DefaultExchange(context), model, out);
		EPackage back = (EPackage) emf.unmarshal(new DefaultExchange(context), new ByteArrayInputStream(out.toByteArray()));
		assertEquals("http://example.org/shop", back.getNsURI());
		assertEquals("Order", back.getEClassifiers().get(0).getName());
	}
}
