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
package org.eclipse.fennec.camel.emf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The data format without Camel and OSGi: the Ecore model itself is the model (an EPackage is an
 * EObject), the resource set factory a plain resource set.
 */
class EmfDataFormatTest {

	private static EPackage model() {
		EPackage p = EcoreFactory.eINSTANCE.createEPackage();
		p.setName("shop");
		p.setNsURI("http://example.org/shop");
		EClass order = EcoreFactory.eINSTANCE.createEClass();
		order.setName("Order");
		p.getEClassifiers().add(order);
		return p;
	}

	private static EmfDataFormat dataFormat(String format) {
		EmfDataFormat df = new EmfDataFormat(ResourceSetImpl::new);
		df.setFormat(format);
		return df;
	}

	@ParameterizedTest
	@ValueSource(strings = { "xmi", "binary" })
	void roundTrip(String format) throws Exception {
		EPackage original = model();
		EmfDataFormat df = dataFormat(format);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		df.marshal(null, original, out);
		assertTrue(original.eResource() == null, "marshal must not move the body into a resource");
		Object back = df.unmarshal(null, new ByteArrayInputStream(out.toByteArray()));
		EPackage copy = (EPackage) back;
		assertNotSame(original, copy);
		assertEquals("http://example.org/shop", copy.getNsURI());
		assertEquals("Order", copy.getEClassifiers().get(0).getName());
		if ("xmi".equals(format)) {
			assertTrue(out.toString(StandardCharsets.UTF_8).contains("xmi:version"));
		}
	}

	@Test
	void nsURIIsChecked() {
		EmfDataFormat df = dataFormat("xmi");
		df.setNsURI("http://example.de/person/1.0");
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> df.marshal(null, model(), new ByteArrayOutputStream()));
		assertTrue(e.getMessage().contains(EcorePackage.eNS_URI), e.getMessage());
	}

	@Test
	void unknownFormat() {
		assertThrows(IllegalArgumentException.class, () -> dataFormat("json"));
	}
}
