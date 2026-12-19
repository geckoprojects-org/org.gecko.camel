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
package org.eclipse.fennec.camel.ddsr;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;

import org.apache.camel.Component;
import org.apache.camel.Consumer;
import org.apache.camel.Exchange;
import org.apache.camel.Expression;
import org.apache.camel.Processor;
import org.apache.camel.Producer;
import org.apache.camel.spi.Language;
import org.apache.camel.support.DefaultEndpoint;
import org.eclipse.fennec.services.Parameter;
import org.eclipse.fennec.services.ServiceOperation;
import org.eclipse.fennec.services.client.DdsrServiceException;
import org.eclipse.fennec.services.client.DdsrServiceUnavailableException;
import org.eclipse.fennec.services.client.ServiceLocator;

/**
 * An operation of a DDSR service: {@code ddsr:<interface>/<operation>}. The implementation is looked
 * up in DDSR (optionally narrowed by {@code filter}), the operation and its parameters come from its
 * descriptor.
 * <p>
 * <b>Arguments</b>, per parameter of the operation, the first that applies:
 * <ol>
 * <li>the endpoint parameter {@code arg.<parameter>}, a simple expression;</li>
 * <li>the header {@value #ARGUMENT}{@code <parameter>};</li>
 * <li>without any {@code arg.} mapping: the body for an operation with one parameter, the entry of a
 * {@code Map} body for one with several (a join in the flow puts it together).</li>
 * </ol>
 * A value is converted to the type the parameter declares (data types and primitives); model
 * objects go as they are. A parameter without value fails the exchange unless it is optional.
 * <p>
 * <b>Producer</b>: calls the operation asynchronously; the result becomes the body (an operation
 * without result leaves the body). A STREAM or BROADCAST operation is collected into a list until
 * it completes.
 * <p>
 * <b>Consumer</b> (STREAM and BROADCAST only): every element becomes an exchange. The subscription
 * follows the provider: when the stream ends or fails, or no implementation is there, it subscribes
 * again after {@code reconnectDelay}.
 * <p>
 * <b>Errors</b>: a declared service error fails the exchange with a {@link DdsrServiceException}
 * and the headers {@value #ERROR} (its name) and {@value #STATUS}; after a transport failure the
 * call is made once more on another implementation (rebind); no implementation fails with a
 * {@link DdsrServiceUnavailableException}.
 */
public class DdsrEndpoint extends DefaultEndpoint {

	/** The name of the declared error of a failed call. */
	public static final String ERROR = "CamelDdsrError";
	/** The status of a failed call (HTTP status over REST). */
	public static final String STATUS = "CamelDdsrStatus";
	/** The DDSR reference id of the implementation that was called. */
	public static final String REFERENCE = "CamelDdsrReference";
	/** Prefix of the headers that give an argument: {@code CamelDdsrArg.<parameter>}. */
	public static final String ARGUMENT = "CamelDdsrArg.";

	private final String interfaceName;
	private final String operationName;
	private final Map<String, Object> argumentTexts;
	private final Map<String, Expression> arguments = new LinkedHashMap<>();
	private final Ddsr ddsr;
	private String filter;
	private String nsURI;
	private long reconnectDelay = 5000;
	private volatile ServiceLocator locator;

	DdsrEndpoint(String uri, Component component, String interfaceName, String operationName,
			Map<String, Object> argumentTexts, Ddsr ddsr) {
		super(uri, component);
		this.interfaceName = interfaceName;
		this.operationName = operationName;
		this.argumentTexts = argumentTexts;
		this.ddsr = ddsr;
	}

	public String getInterfaceName() {
		return interfaceName;
	}

	public String getOperationName() {
		return operationName;
	}

	/** LDAP filter on the implementation (its properties); default any. */
	public void setFilter(String filter) {
		this.filter = filter;
	}

	public String getFilter() {
		return filter;
	}

	/** The models of the payload (comma-separated nsURIs): a requirement of the flow, not used here. */
	public void setNsURI(String nsURI) {
		this.nsURI = nsURI;
	}

	public String getNsURI() {
		return nsURI;
	}

	/** Consumer: milliseconds before it subscribes again (default 5000). */
	public void setReconnectDelay(long reconnectDelay) {
		this.reconnectDelay = reconnectDelay;
	}

	public long getReconnectDelay() {
		return reconnectDelay;
	}

	Ddsr ddsr() {
		return ddsr;
	}

	@Override
	protected void doInit() throws Exception {
		super.doInit();
		Language simple = getCamelContext().resolveLanguage("simple");
		argumentTexts.forEach((name, text) -> {
			Expression expression = simple.createExpression(String.valueOf(text));
			expression.init(getCamelContext());
			arguments.put(name, expression);
		});
	}

	/** The implementation, looked up once and kept until it fails. */
	ServiceLocator locator() {
		ServiceLocator current = locator;
		if (current == null) {
			current = ddsr.locate(interfaceName, filter);
			locator = current;
		}
		return current;
	}

	/** Forgets the implementation, so that the next call looks up again. */
	void forget(ServiceLocator failed) {
		if (failed == null || locator == failed) {
			locator = null;
		}
	}

	ServiceOperation operation(ServiceLocator current) {
		return Operations.of(current, interfaceName, operationName);
	}

	/**
	 * The arguments of the call by parameter name (see the class comment).
	 *
	 * @throws IllegalArgumentException if a mapping names no parameter or a parameter has no value
	 */
	Map<String, Object> arguments(ServiceOperation op, Exchange exchange) throws Exception {
		for (String mapped : arguments.keySet()) {
			if (op.getParameters().stream().noneMatch(p -> mapped.equals(p.getName()))) {
				throw new IllegalArgumentException(interfaceName + "/" + operationName + " has no parameter " + mapped + " "
						+ op.getParameters().stream().map(Parameter::getName).toList());
			}
		}
		var message = exchange.getMessage();
		Object body = message.getBody();
		Map<String, Object> result = new LinkedHashMap<>();
		for (Parameter p : op.getParameters()) {
			Object value;
			boolean present;
			if (arguments.containsKey(p.getName())) {
				value = arguments.get(p.getName()).evaluate(exchange, Object.class);
				present = true;
			} else if (message.getHeaders().containsKey(ARGUMENT + p.getName())) {
				value = message.getHeader(ARGUMENT + p.getName());
				present = true;
			} else if (arguments.isEmpty() && op.getParameters().size() == 1) {
				value = body;
				present = true;
			} else if (arguments.isEmpty() && body instanceof Map<?, ?> map && map.containsKey(p.getName())) {
				value = map.get(p.getName());
				present = true;
			} else {
				value = null;
				present = false;
			}
			if (!present || value == null) {
				if (p.isOptional()) {
					continue;
				}
				throw new IllegalArgumentException("no value for the parameter " + p.getName() + " of " + interfaceName + "/"
						+ operationName);
			}
			Class<?> type = Operations.javaType(p);
			result.put(p.getName(), type == null || type.isInstance(value) ? value
					: getCamelContext().getTypeConverter().mandatoryConvertTo(type, exchange, value));
		}
		return result;
	}

	/** Fails the exchange; a declared service error also sets {@value #ERROR} and {@value #STATUS}. */
	static void fail(Exchange exchange, Throwable failure) {
		Throwable cause = failure instanceof CompletionException && failure.getCause() != null ? failure.getCause() : failure;
		if (cause instanceof DdsrServiceException declared) {
			if (declared.declared() != null) {
				exchange.getMessage().setHeader(ERROR, declared.declared().getName());
			}
			exchange.getMessage().setHeader(STATUS, declared.status());
		}
		exchange.setException(cause);
	}

	@Override
	public Producer createProducer() {
		return new DdsrProducer(this);
	}

	@Override
	public Consumer createConsumer(Processor processor) throws Exception {
		DdsrConsumer consumer = new DdsrConsumer(this, processor);
		configureConsumer(consumer);
		return consumer;
	}
}
