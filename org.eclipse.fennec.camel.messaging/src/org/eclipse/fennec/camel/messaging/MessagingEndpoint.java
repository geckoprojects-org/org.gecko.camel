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
package org.eclipse.fennec.camel.messaging;

import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.camel.Component;
import org.apache.camel.Consumer;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.Producer;
import org.apache.camel.support.DefaultConsumer;
import org.apache.camel.support.DefaultEndpoint;
import org.apache.camel.support.DefaultProducer;
import org.gecko.messaging.api.Message;
import org.gecko.messaging.api.MessageContext;

/**
 * A channel of a messaging instance ({@code target} = its {@code osgi.messaging.name}; without it,
 * any instance).
 * <ul>
 * <li>Consumer: every message of the channel becomes an exchange; body = the payload (byte[]),
 * headers = the message headers plus {@value #CHANNEL}, {@value #CORRELATION_ID} and
 * {@code Content-Type}. The subscription follows the instance: it starts when the instance is
 * there and again after it was gone.</li>
 * <li>Producer: publishes the body (converted to byte[]) to the channel (or the one of the header
 * {@value #OVERRIDE_CHANNEL}, which is removed); headers with a String, Number or Boolean value that are not Camel's own
 * become message headers, {@code Content-Type} the content type. Fails if there is no such
 * instance.</li>
 * </ul>
 */
public class MessagingEndpoint extends DefaultEndpoint {

	public static final String CHANNEL = "CamelMessagingChannel";
	public static final String CORRELATION_ID = "CamelMessagingCorrelationId";
	/**
	 * For the producer: a channel instead of the endpoint's, used once and removed (not
	 * {@value #CHANNEL}: a received message carries that one, and a route from one channel to another
	 * would publish back to where it came from).
	 */
	public static final String OVERRIDE_CHANNEL = "CamelMessagingOverrideChannel";

	private final String channel;
	private final Messaging messaging;
	private String target;

	MessagingEndpoint(String uri, Component component, String channel, Messaging messaging) {
		super(uri, component);
		this.channel = channel;
		this.messaging = messaging;
	}

	/** The messaging instance (osgi.messaging.name); default any. */
	public void setTarget(String target) {
		this.target = target;
	}

	public String getTarget() {
		return target;
	}

	public String getChannel() {
		return channel;
	}

	/** The Camel headers that become message headers. */
	static Map<String, Object> messageHeaders(Map<String, Object> camelHeaders) {
		Map<String, Object> headers = new LinkedHashMap<>();
		camelHeaders.forEach((key, value) -> {
			if (!key.startsWith("Camel") && !Exchange.CONTENT_TYPE.equalsIgnoreCase(key)
					&& (value instanceof String || value instanceof Number || value instanceof Boolean)) {
				headers.put(key, value);
			}
		});
		return headers;
	}

	@Override
	public Producer createProducer() {
		return new DefaultProducer(this) {
			@Override
			public void process(Exchange exchange) throws Exception {
				var message = exchange.getMessage();
				byte[] payload = message.getMandatoryBody(byte[].class);
				String override = message.removeHeader(OVERRIDE_CHANNEL) instanceof String o ? o : null;
				String to = override == null ? channel : override;
				messaging.publish(target, to, ByteBuffer.wrap(payload), message.getHeader(Exchange.CONTENT_TYPE, String.class),
						messageHeaders(message.getHeaders()));
			}
		};
	}

	@Override
	public Consumer createConsumer(Processor processor) throws Exception {
		DefaultConsumer consumer = new DefaultConsumer(this, processor) {

			private AutoCloseable subscription;

			@Override
			protected void doStart() throws Exception {
				super.doStart();
				subscription = messaging.subscribe(target, channel, this::receive);
			}

			@Override
			protected void doStop() throws Exception {
				if (subscription != null) {
					subscription.close();
					subscription = null;
				}
				super.doStop();
			}

			private void receive(Message received) {
				Exchange exchange = createExchange(false);
				try {
					MessageContext context = received.getContext();
					ByteBuffer buffer = received.payload().duplicate();
					byte[] payload = new byte[buffer.remaining()];
					buffer.get(payload);
					var message = exchange.getMessage();
					message.setBody(payload);
					if (context != null) {
						if (context.getHeaders() != null) {
							context.getHeaders().forEach(message::setHeader);
						}
						message.setHeader(CHANNEL, context.getChannel() == null ? channel : context.getChannel());
						if (context.getCorrelationId() != null) {
							message.setHeader(CORRELATION_ID, context.getCorrelationId());
						}
						if (context.getContentType() != null) {
							message.setHeader(Exchange.CONTENT_TYPE, context.getContentType());
						}
					} else {
						message.setHeader(CHANNEL, channel);
					}
					getProcessor().process(exchange);
				} catch (Exception e) {
					exchange.setException(e);
				} finally {
					if (exchange.getException() != null) {
						getExceptionHandler().handleException("Error processing a message of " + channel, exchange,
								exchange.getException());
					}
					releaseExchange(exchange, false);
				}
			}
		};
		configureConsumer(consumer);
		return consumer;
	}
}
