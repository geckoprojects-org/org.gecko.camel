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

import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.camel.Exchange;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.spi.DataFormatName;
import org.apache.camel.support.service.ServiceSupport;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.BinaryResourceImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.eclipse.fennec.emf.osgi.ResourceSetFactory;

/**
 * Camel data format {@value #NAME}: an EObject to XMI or EMF binary and back. Each message gets a
 * resource set of its own from the {@link ResourceSetFactory}, which knows the registered models.
 * <p>
 * Marshal saves a copy of the body, so the object stays where it is. Unmarshal gives the root object,
 * or the list of root objects if the resource has several.
 */
public class EmfDataFormat extends ServiceSupport implements DataFormat, DataFormatName {

	public static final String NAME = "emf";
	public static final String FORMAT_XMI = "xmi";
	public static final String FORMAT_BINARY = "binary";

	private final ResourceSetFactory resourceSetFactory;
	private String format = FORMAT_XMI;
	private String nsURI;

	public EmfDataFormat(ResourceSetFactory resourceSetFactory) {
		this.resourceSetFactory = resourceSetFactory;
	}

	@Override
	public String getDataFormatName() {
		return NAME;
	}

	public String getFormat() {
		return format;
	}

	/**
	 * {@value #FORMAT_XMI} (default) or {@value #FORMAT_BINARY}.
	 */
	public void setFormat(String format) {
		if (!FORMAT_XMI.equals(format) && !FORMAT_BINARY.equals(format)) {
			throw new IllegalArgumentException("format must be xmi or binary: " + format);
		}
		this.format = format;
	}

	public String getNsURI() {
		return nsURI;
	}

	/**
	 * The namespace URI of the model; when set, the root objects must belong to it.
	 */
	public void setNsURI(String nsURI) {
		this.nsURI = nsURI;
	}

	@Override
	public void marshal(Exchange exchange, Object graph, OutputStream stream) throws Exception {
		if (!(graph instanceof EObject eObject)) {
			throw new IllegalArgumentException("emf marshals EObjects, not " + (graph == null ? "null" : graph.getClass().getName()));
		}
		check(eObject);
		Resource resource = resource(resourceSetFactory.createResourceSet());
		resource.getContents().add(EcoreUtil.copy(eObject));
		resource.save(stream, options());
	}

	@Override
	public Object unmarshal(Exchange exchange, InputStream stream) throws Exception {
		Resource resource = resource(resourceSetFactory.createResourceSet());
		resource.load(stream, options());
		if (resource.getContents().isEmpty()) {
			return null;
		}
		resource.getContents().forEach(this::check);
		return resource.getContents().size() == 1 ? resource.getContents().get(0) : List.copyOf(resource.getContents());
	}

	private void check(EObject eObject) {
		if (nsURI != null && !nsURI.equals(eObject.eClass().getEPackage().getNsURI())) {
			throw new IllegalArgumentException("emf expects objects of " + nsURI + ", not of "
					+ eObject.eClass().getEPackage().getNsURI() + " (" + eObject.eClass().getName() + ")");
		}
	}

	private Resource resource(ResourceSet resourceSet) {
		Resource resource = FORMAT_BINARY.equals(format) ? new BinaryResourceImpl(URI.createURI("camel.bin"))
				: new XMIResourceImpl(URI.createURI("camel.xmi"));
		resourceSet.getResources().add(resource);
		return resource;
	}

	private Map<String, Object> options() {
		Map<String, Object> options = new HashMap<>();
		if (FORMAT_XMI.equals(format)) {
			options.put(XMLResource.OPTION_ENCODING, "UTF-8");
		}
		return options;
	}

	@Override
	protected void doStart() {
		// nothing to start: a resource set per message
	}

	@Override
	protected void doStop() {
		// nothing to stop
	}
}
