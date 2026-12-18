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

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.Expression;
import org.apache.camel.Predicate;
import org.apache.camel.RuntimeCamelException;
import org.apache.camel.spi.Language;
import org.apache.camel.support.service.ServiceSupport;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.fennec.m2x.ocl.api.OclContext;
import org.eclipse.fennec.m2x.ocl.api.OclEngine;
import org.eclipse.fennec.m2x.ocl.api.OclInvalid;
import org.eclipse.fennec.m2x.ocl.api.OclParseException;

/**
 * Camel language {@value #NAME}: OCL expressions and predicates over the body, which must be an
 * EObject ({@code self}). A predicate is true only for the Boolean true (null and invalid are false);
 * an expression that is invalid for the body fails the exchange.
 * <p>
 * One engine per language instance (one per Camel context); evaluations are serialized on it.
 */
public class OclLanguage extends ServiceSupport implements Language {

	public static final String NAME = "ocl";

	private final EngineSource<OclEngine> engines;
	private OclEngine engine;

	OclLanguage(EngineSource<OclEngine> engines) {
		this.engines = engines;
	}

	@Override
	public Predicate createPredicate(String expression) {
		return new OclExpression(expression);
	}

	@Override
	public Expression createExpression(String expression) {
		return new OclExpression(expression);
	}

	private synchronized Object evaluate(String text, Exchange exchange) {
		Object body = exchange.getMessage().getBody();
		if (!(body instanceof EObject self)) {
			throw new RuntimeCamelException("ocl needs an EObject body, not " + (body == null ? "null" : body.getClass().getName()));
		}
		if (engine == null) {
			engine = engines.get();
		}
		try {
			return engine.evaluate(text, OclContext.of(self));
		} catch (OclParseException e) {
			throw new RuntimeCamelException("OCL expression does not parse for " + self.eClass().getName() + ": " + text, e);
		}
	}

	@Override
	protected synchronized void doStop() {
		if (engine != null) {
			engines.release(engine);
			engine = null;
		}
	}

	private final class OclExpression implements Expression, Predicate {

		private final String text;

		OclExpression(String text) {
			this.text = text;
		}

		@Override
		public void init(CamelContext context) {
			// nothing to prepare: the engine parses and caches on first use
		}

		@Override
		public boolean matches(Exchange exchange) {
			return Boolean.TRUE.equals(OclLanguage.this.evaluate(text, exchange));
		}

		@Override
		public <T> T evaluate(Exchange exchange, Class<T> type) {
			Object value = OclLanguage.this.evaluate(text, exchange);
			if (value instanceof OclInvalid) {
				throw new RuntimeCamelException("OCL expression is invalid for this body: " + text);
			}
			return exchange.getContext().getTypeConverter().convertTo(type, exchange, value);
		}

		@Override
		public String toString() {
			return "ocl{" + text + "}";
		}
	}
}
