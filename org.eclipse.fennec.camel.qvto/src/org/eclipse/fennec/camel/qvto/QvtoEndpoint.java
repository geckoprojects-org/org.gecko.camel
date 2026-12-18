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
package org.eclipse.fennec.camel.qvto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.camel.Component;
import org.apache.camel.Consumer;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.Producer;
import org.apache.camel.support.DefaultEndpoint;
import org.apache.camel.support.DefaultProducer;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.fennec.m2x.model.qvtoperational.OperationalTransformation;
import org.eclipse.fennec.m2x.qvto.api.BasicQvtoModelExtent;
import org.eclipse.fennec.m2x.qvto.api.QvtoEngine;
import org.eclipse.fennec.m2x.qvto.api.QvtoExecutionContext;
import org.eclipse.fennec.m2x.qvto.api.QvtoExecutionResult;

/**
 * Runs a transformation with one input and one output model, in this order of its parameters
 * ({@code transformation T(in a : A, out b : B)}): the input model is the body (an EObject or a
 * collection of EObjects), the body becomes the output model: its one root object, or the list of
 * its roots (objects of the output extent without container). The source is parsed once when the endpoint starts. A failing transformation fails the
 * exchange ({@link QvtoTransformationException}); the messages of a successful one (log output,
 * warnings) go into the header {@value #DIAGNOSTICS}.
 */
public class QvtoEndpoint extends DefaultEndpoint {

	public static final String DIAGNOSTICS = "CamelQvtoDiagnostics";

	private final String name;
	private final EngineSource<QvtoEngine> engines;
	private String source;
	private String nsURI;

	private QvtoEngine engine;
	private OperationalTransformation transformation;

	QvtoEndpoint(String uri, Component component, String name, EngineSource<QvtoEngine> engines) {
		super(uri, component);
		this.name = name;
		this.engines = engines;
	}

	/** The transformation: property:&lt;name&gt; or a resource URI; default the property named like the endpoint. */
	public void setSource(String source) {
		this.source = source;
	}

	public String getSource() {
		return source;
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
		transformation = engine.parse(Sources.resolve(getCamelContext(), source, name), name);
	}

	@Override
	protected void doStop() throws Exception {
		if (engine != null) {
			engines.release(engine);
			engine = null;
			transformation = null;
		}
		super.doStop();
	}

	synchronized QvtoExecutionResult transform(List<EObject> input, BasicQvtoModelExtent out) {
		return engine.execute(transformation, QvtoExecutionContext.of(new BasicQvtoModelExtent(input), out));
	}

	static List<String> messages(List<? extends Diagnostic> diagnostics) {
		List<String> messages = new ArrayList<>();
		for (Diagnostic d : diagnostics) {
			messages.add(d.getMessage());
			for (Diagnostic child : d.getChildren()) {
				messages.add(child.getMessage());
			}
		}
		return messages;
	}

	@Override
	public Producer createProducer() {
		return new DefaultProducer(this) {
			@Override
			public void process(Exchange exchange) throws Exception {
				Object body = exchange.getMessage().getBody();
				List<EObject> input = new ArrayList<>();
				if (body instanceof EObject eObject) {
					input.add(eObject);
				} else if (body instanceof Collection<?> collection) {
					for (Object o : collection) {
						input.add((EObject) o);
					}
				} else {
					input.add(exchange.getMessage().getMandatoryBody(EObject.class));
				}
				BasicQvtoModelExtent out = new BasicQvtoModelExtent();
				QvtoExecutionResult result = transform(input, out);
				List<String> messages = messages(result.diagnostics());
				if (!result.isSuccess()) {
					throw new QvtoTransformationException(name, messages);
				}
				// the extent holds every object the transformation created; the model is its roots
				List<EObject> output = out.getContents().stream().filter(o -> o.eContainer() == null).toList();
				exchange.getMessage().setBody(output.size() == 1 ? output.get(0) : output);
				exchange.getMessage().setHeader(DIAGNOSTICS, messages);
			}
		};
	}

	@Override
	public Consumer createConsumer(Processor processor) {
		throw new UnsupportedOperationException("qvto is a producer only: " + getEndpointUri());
	}
}
