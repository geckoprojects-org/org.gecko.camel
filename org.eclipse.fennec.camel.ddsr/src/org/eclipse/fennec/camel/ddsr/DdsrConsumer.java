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

import java.util.Map;
import java.util.concurrent.Flow;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.support.DefaultConsumer;
import org.eclipse.fennec.services.ServiceOperation;
import org.eclipse.fennec.services.client.DdsrServiceUnavailableException;
import org.eclipse.fennec.services.client.ServiceLocator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Subscribes to a STREAM or BROADCAST operation; every element becomes an exchange. Subscribes
 * again after the reconnect delay when the stream ends or fails or no implementation is there. An
 * operation that delivers a value is refused once and not retried.
 */
final class DdsrConsumer extends DefaultConsumer {

	private static final Logger LOG = LoggerFactory.getLogger(DdsrConsumer.class);

	private final DdsrEndpoint endpoint;
	private ScheduledExecutorService scheduler;
	private volatile Flow.Subscription subscription;
	private volatile boolean running;

	DdsrConsumer(DdsrEndpoint endpoint, Processor processor) {
		super(endpoint, processor);
		this.endpoint = endpoint;
	}

	@Override
	protected void doStart() throws Exception {
		super.doStart();
		running = true;
		scheduler = getEndpoint().getCamelContext().getExecutorServiceManager().newSingleThreadScheduledExecutor(this,
				"ddsr " + endpoint.getInterfaceName() + "/" + endpoint.getOperationName());
		scheduler.execute(this::subscribe);
	}

	@Override
	protected void doStop() throws Exception {
		running = false;
		Flow.Subscription current = subscription;
		subscription = null;
		if (current != null) {
			current.cancel();
		}
		if (scheduler != null) {
			getEndpoint().getCamelContext().getExecutorServiceManager().shutdownNow(scheduler);
			scheduler = null;
		}
		super.doStop();
	}

	private void again() {
		ScheduledExecutorService current = scheduler;
		if (running && current != null && !current.isShutdown()) {
			current.schedule(this::subscribe, endpoint.getReconnectDelay(), TimeUnit.MILLISECONDS);
		}
	}

	private void subscribe() {
		if (!running) {
			return;
		}
		ServiceLocator locator = null;
		try {
			locator = endpoint.locator();
			ServiceOperation op = endpoint.operation(locator);
			if (!Operations.streams(op)) {
				LOG.error("{}/{} delivers a value, not a stream: call it as a producer", endpoint.getInterfaceName(),
						endpoint.getOperationName());
				return;
			}
			Exchange empty = createExchange(false);
			Map<String, Object> arguments;
			try {
				arguments = endpoint.arguments(op, empty);
			} finally {
				releaseExchange(empty, false);
			}
			String reference = locator.reference() == null ? null : locator.reference().getId();
			ServiceLocator subscribed = locator;
			endpoint.ddsr().invoker(locator, true).invokeStream(locator, op.getName(), arguments)
					.subscribe(new Elements(subscribed, reference));
		} catch (Exception e) {
			if (e instanceof DdsrServiceUnavailableException) {
				endpoint.forget(locator);
				LOG.debug("{}: {}", endpoint.getInterfaceName(), e.getMessage());
			} else {
				LOG.warn("Cannot subscribe to {}/{}: {}", endpoint.getInterfaceName(), endpoint.getOperationName(),
						e.getMessage());
			}
			again();
		}
	}

	private final class Elements implements Flow.Subscriber<Object> {

		private final ServiceLocator locator;
		private final String reference;

		Elements(ServiceLocator locator, String reference) {
			this.locator = locator;
			this.reference = reference;
		}

		@Override
		public void onSubscribe(Flow.Subscription s) {
			if (!running) {
				s.cancel();
				return;
			}
			subscription = s;
			s.request(1);
		}

		@Override
		public void onNext(Object element) {
			Exchange exchange = createExchange(false);
			try {
				exchange.getMessage().setBody(element);
				if (reference != null) {
					exchange.getMessage().setHeader(DdsrEndpoint.REFERENCE, reference);
				}
				getProcessor().process(exchange);
			} catch (Exception e) {
				exchange.setException(e);
			} finally {
				if (exchange.getException() != null) {
					getExceptionHandler().handleException("Error processing an element of " + endpoint.getInterfaceName()
							+ "/" + endpoint.getOperationName(), exchange, exchange.getException());
				}
				releaseExchange(exchange, false);
			}
			Flow.Subscription current = subscription;
			if (current != null) {
				current.request(1);
			}
		}

		@Override
		public void onError(Throwable failure) {
			subscription = null;
			endpoint.forget(locator);
			LOG.warn("The stream of {}/{} failed: {}", endpoint.getInterfaceName(), endpoint.getOperationName(),
					failure.getMessage());
			again();
		}

		@Override
		public void onComplete() {
			subscription = null;
			LOG.debug("The stream of {}/{} ended", endpoint.getInterfaceName(), endpoint.getOperationName());
			again();
		}
	}
}
