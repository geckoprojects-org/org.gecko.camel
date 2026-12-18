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

import java.util.ArrayList;
import java.util.List;

import org.apache.camel.Component;
import org.apache.camel.Consumer;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.Producer;
import org.apache.camel.support.DefaultEndpoint;
import org.apache.camel.support.DefaultProducer;
import org.eclipse.emf.common.util.BasicDiagnostic;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.Diagnostician;
import org.eclipse.fennec.m2x.ocl.api.OclEngine;
import org.eclipse.fennec.m2x.ocl.engine.OclDocumentValidator;

/**
 * Validates the body (an EObject, with everything it contains) against the invariants of a Complete
 * OCL document, optionally also the structural constraints of its model (multiplicities ...).
 * The result goes into the headers {@value #VALID} (Boolean) and {@value #DIAGNOSTICS} (the messages);
 * with {@code failOnInvalid=true} an invalid body fails the exchange ({@link OclValidationException}).
 * The body is not changed.
 */
public class OclEndpoint extends DefaultEndpoint {

	public static final String VALID = "CamelOclValid";
	public static final String DIAGNOSTICS = "CamelOclDiagnostics";

	private final String name;
	private final EngineSource<OclEngine> engines;
	private String document;
	private String nsURI;
	private boolean failOnInvalid;
	private boolean structural;

	private OclEngine engine;
	private OclDocumentValidator validator;

	OclEndpoint(String uri, Component component, String name, EngineSource<OclEngine> engines) {
		super(uri, component);
		this.name = name;
		this.engines = engines;
	}

	/** The Complete OCL document: property:&lt;name&gt; or a resource URI; default the property named like the endpoint. */
	public void setDocument(String document) {
		this.document = document;
	}

	public String getDocument() {
		return document;
	}

	/** Whether an invalid body fails the exchange (default false: headers only). */
	public void setFailOnInvalid(boolean failOnInvalid) {
		this.failOnInvalid = failOnInvalid;
	}

	public boolean isFailOnInvalid() {
		return failOnInvalid;
	}

	/** Whether the structural constraints of the model are checked too (default false). */
	public void setStructural(boolean structural) {
		this.structural = structural;
	}

	public boolean isStructural() {
		return structural;
	}

	/**
	 * The namespace URIs of the models the endpoint works on, comma-separated. The endpoint does not
	 * use it: it tells the flow which models it requires (resolver, executor), as the property nsURI
	 * of the data format emf does.
	 */
	public void setNsURI(String nsURI) {
		this.nsURI = nsURI;
	}

	public String getNsURI() {
		return nsURI;
	}

	@Override
	protected void doStart() throws Exception {
		super.doStart();
		engine = engines.get();
		engine.loadDocument(Sources.resolve(getCamelContext(), document, name));
		validator = new OclDocumentValidator(engine);
	}

	@Override
	protected void doStop() throws Exception {
		if (engine != null) {
			engines.release(engine);
			engine = null;
			validator = null;
		}
		super.doStop();
	}

	/**
	 * The diagnostics of the object and of everything it contains.
	 */
	synchronized Diagnostic validate(EObject root) {
		BasicDiagnostic chain = new BasicDiagnostic();
		if (structural) {
			Diagnostician.INSTANCE.validate(root, chain);
		}
		validator.validate(root, chain, null);
		for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
			validator.validate(it.next(), chain, null);
		}
		return chain;
	}

	@Override
	public Producer createProducer() {
		return new DefaultProducer(this) {
			@Override
			public void process(Exchange exchange) throws Exception {
				EObject body = exchange.getMessage().getMandatoryBody(EObject.class);
				Diagnostic diagnostic = validate(body);
				List<String> messages = new ArrayList<>();
				for (Diagnostic d : diagnostic.getChildren()) {
					if (d.getSeverity() >= Diagnostic.WARNING) {
						messages.add(d.getMessage());
					}
				}
				boolean valid = diagnostic.getSeverity() < Diagnostic.ERROR;
				exchange.getMessage().setHeader(VALID, valid);
				exchange.getMessage().setHeader(DIAGNOSTICS, messages);
				if (!valid && failOnInvalid) {
					throw new OclValidationException(name, messages);
				}
			}
		};
	}

	@Override
	public Consumer createConsumer(Processor processor) {
		throw new UnsupportedOperationException("ocl is a producer only: " + getEndpointUri());
	}
}
