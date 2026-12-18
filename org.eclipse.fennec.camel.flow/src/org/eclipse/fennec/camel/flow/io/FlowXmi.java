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
package org.eclipse.fennec.camel.flow.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowPackage;

/**
 * Reads and writes a flow as XMI text, with plain EMF (no registry or OSGi service needed).
 */
public final class FlowXmi {

	private FlowXmi() {
	}

	/**
	 * The flow as XMI text (UTF-8). The flow itself is not moved out of its resource.
	 */
	public static String toXmi(Flow flow) throws IOException {
		Resource resource = new XMIResourceImpl(URI.createURI("flow.xmi"));
		resource.getContents().add(EcoreUtil.copy(flow));
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		resource.save(out, Map.of(XMLResource.OPTION_ENCODING, "UTF-8"));
		return out.toString(StandardCharsets.UTF_8);
	}

	/**
	 * The flow of an XMI text.
	 *
	 * @throws IOException if the text is no XMI or holds no flow
	 */
	public static Flow fromXmi(String xmi) throws IOException {
		ResourceSet resourceSet = new ResourceSetImpl();
		resourceSet.getPackageRegistry().put(FlowPackage.eNS_URI, FlowPackage.eINSTANCE);
		Resource resource = new XMIResourceImpl(URI.createURI("flow.xmi"));
		resourceSet.getResources().add(resource);
		resource.load(new ByteArrayInputStream(xmi.getBytes(StandardCharsets.UTF_8)), Map.of());
		EObject root = resource.getContents().isEmpty() ? null : resource.getContents().get(0);
		if (root instanceof Flow flow) {
			return flow;
		}
		throw new IOException("No flow in the XMI: " + (root == null ? "empty" : root.eClass().getName()));
	}
}
