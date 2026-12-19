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
import java.util.Iterator;
import java.util.Map;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowPackage;
import org.eclipse.fennec.camel.flow.Log;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;

/**
 * Reads and writes a flow as XMI text, with plain EMF (no registry or OSGi service needed).
 */
public final class FlowXmi {

	private static final String SIMPLE = "simple";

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
	 * The flow as XMI text for the configuration of a feature: the simple expressions and log messages
	 * use Camel's alternative syntax {@code $simple{...}} instead of {@code ${...}}, so that the variable
	 * substitution of the Feature Launcher / Feature Runtime cannot touch them (a launcher that does not
	 * retain unknown placeholders, or a feature variable named like {@code header.id}). So are the
	 * endpoint parameters that are simple expressions ({@link FunctionalRequirement#SIMPLE_PARAMETER_PREFIX}).
	 * Other texts (scripts in properties, other endpoint parameters) are left as they are.
	 */
	public static String toFeatureXmi(Flow flow) throws IOException {
		Flow copy = EcoreUtil.copy(flow);
		for (Iterator<EObject> it = copy.eAllContents(); it.hasNext();) {
			EObject o = it.next();
			if (o instanceof Expression e && SIMPLE.equals(e.getLanguage()) && e.getText() != null) {
				e.setText(simpleSyntax(e.getText()));
			} else if (o instanceof Log log && log.getMessage() != null) {
				log.setMessage(simpleSyntax(log.getMessage()));
			} else if (o instanceof Endpoint endpoint) {
				endpoint.getParameters().stream().filter(FunctionalRequirement::isSimple)
						.forEach(p -> p.setValue(simpleSyntax(p.getValue())));
			}
		}
		return toXmi(copy);
	}

	/**
	 * A simple expression with {@code $simple{} as the start token of its functions.
	 */
	public static String simpleSyntax(String text) {
		return text.replace("${", "$simple{");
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
