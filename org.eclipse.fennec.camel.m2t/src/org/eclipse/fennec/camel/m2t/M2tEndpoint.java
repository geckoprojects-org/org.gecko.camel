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
package org.eclipse.fennec.camel.m2t;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.camel.Component;
import org.apache.camel.Consumer;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.Producer;
import org.apache.camel.support.DefaultEndpoint;
import org.apache.camel.support.DefaultProducer;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.fennec.m2x.m2t.api.M2tContext;
import org.eclipse.fennec.m2x.m2t.api.M2tEngine;
import org.eclipse.fennec.m2x.m2t.api.M2tResult;
import org.eclipse.fennec.m2x.model.m2t.Module;

/**
 * Generates text from the body (an EObject) with a template module, in memory (nothing is written
 * to disk). The entry template is the one named by {@code template}, otherwise the module's main
 * template. The body becomes the text: the content of the one file the templates generate, the
 * standard output if they generate no file, or the map path -&gt; content if several. The header
 * {@value #FILES} always holds the map, {@value #FILE_NAME} the path of a single file.
 */
public class M2tEndpoint extends DefaultEndpoint {

	public static final String FILES = "CamelM2tFiles";
	public static final String FILE_NAME = "CamelM2tFileName";

	private final String name;
	private final EngineSource<M2tEngine> engines;
	private String source;
	private String nsURI;
	private String template;

	private M2tEngine engine;
	private Module module;

	M2tEndpoint(String uri, Component component, String name, EngineSource<M2tEngine> engines) {
		super(uri, component);
		this.name = name;
		this.engines = engines;
	}

	/** The template module: property:&lt;name&gt; or a resource URI; default the property named like the endpoint. */
	public void setSource(String source) {
		this.source = source;
	}

	public String getSource() {
		return source;
	}

	/** The entry template; default the module's main template. */
	public void setTemplate(String template) {
		this.template = template;
	}

	public String getTemplate() {
		return template;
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
		module = engine.parse(Sources.resolve(getCamelContext(), source, name), name);
	}

	@Override
	protected void doStop() throws Exception {
		if (engine != null) {
			engines.release(engine);
			engine = null;
			module = null;
		}
		super.doStop();
	}

	synchronized M2tResult generate(EObject element) {
		M2tContext context = M2tContext.of(element);
		return template == null ? engine.execute(module, context) : engine.execute(module, template, context);
	}

	@Override
	public Producer createProducer() {
		return new DefaultProducer(this) {
			@Override
			public void process(Exchange exchange) throws Exception {
				EObject body = exchange.getMessage().getMandatoryBody(EObject.class);
				M2tResult result = generate(body);
				if (!result.isSuccess()) {
					List<String> messages = new ArrayList<>();
					for (Diagnostic d : result.diagnostics()) {
						messages.add(d.getMessage());
					}
					throw new M2tGenerationException(name, messages);
				}
				Map<String, String> files = result.generatedFiles();
				exchange.getMessage().setHeader(FILES, files);
				if (files.size() == 1) {
					Map.Entry<String, String> file = files.entrySet().iterator().next();
					exchange.getMessage().setHeader(FILE_NAME, file.getKey());
					exchange.getMessage().setBody(file.getValue());
				} else if (files.isEmpty()) {
					exchange.getMessage().setBody(result.standardOutput());
				} else {
					exchange.getMessage().setBody(files);
				}
			}
		};
	}

	@Override
	public Consumer createConsumer(Processor processor) {
		throw new UnsupportedOperationException("m2t is a producer only: " + getEndpointUri());
	}
}
