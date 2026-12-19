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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Flow;
import java.util.function.Consumer;

import org.apache.camel.AsyncCallback;
import org.apache.camel.Exchange;
import org.apache.camel.support.DefaultAsyncProducer;
import org.eclipse.fennec.services.ServiceOperation;
import org.eclipse.fennec.services.client.DdsrException;
import org.eclipse.fennec.services.client.DdsrServiceUnavailableException;
import org.eclipse.fennec.services.client.ServiceInvoker;
import org.eclipse.fennec.services.client.ServiceLocator;
import org.eclipse.fennec.services.client.TrackedServiceLocator;

/**
 * Calls the operation of its endpoint, asynchronously (see {@link DdsrEndpoint}).
 */
final class DdsrProducer extends DefaultAsyncProducer {

	private final DdsrEndpoint endpoint;
	private ExecutorService blocking;

	DdsrProducer(DdsrEndpoint endpoint) {
		super(endpoint);
		this.endpoint = endpoint;
	}

	@Override
	protected void doStart() throws Exception {
		super.doStart();
		blocking = getEndpoint().getCamelContext().getExecutorServiceManager().newDefaultThreadPool(this,
				"ddsr " + endpoint.getInterfaceName() + "/" + endpoint.getOperationName());
	}

	@Override
	protected void doStop() throws Exception {
		if (blocking != null) {
			getEndpoint().getCamelContext().getExecutorServiceManager().shutdown(blocking);
			blocking = null;
		}
		super.doStop();
	}

	@Override
	public boolean process(Exchange exchange, AsyncCallback callback) {
		return call(exchange, callback, true, true);
	}

	/**
	 * @param first the first attempt, on the caller's thread: a failure before the call completes
	 *            synchronously
	 * @return whether it completed synchronously
	 */
	private boolean call(Exchange exchange, AsyncCallback callback, boolean mayRebind, boolean first) {
		ServiceLocator locator = null;
		ServiceOperation op;
		Map<String, Object> arguments;
		ServiceInvoker invoker;
		try {
			locator = endpoint.locator();
			op = endpoint.operation(locator);
			arguments = endpoint.arguments(op, exchange);
			invoker = endpoint.ddsr().invoker(locator, Operations.streams(op));
		} catch (Exception e) {
			if (e instanceof DdsrServiceUnavailableException) {
				endpoint.forget(locator);
			}
			DdsrEndpoint.fail(exchange, e);
			callback.done(first);
			return first;
		}
		if (locator.reference() != null) {
			exchange.getMessage().setHeader(DdsrEndpoint.REFERENCE, locator.reference().getId());
		}
		ServiceLocator called = locator;
		if (Operations.streams(op)) {
			invoker.invokeStream(locator, op.getName(), arguments).subscribe(new Collector(elements -> {
				exchange.getMessage().setBody(elements);
				callback.done(false);
			}, failure -> failed(exchange, callback, called, failure, mayRebind)));
		} else {
			invoker.invokeAsync(locator, op.getName(), arguments, blocking).whenComplete((result, failure) -> {
				if (failure != null) {
					failed(exchange, callback, called, failure, mayRebind);
					return;
				}
				if (Operations.returns(op)) {
					exchange.getMessage().setBody(result);
				}
				callback.done(false);
			});
		}
		return false;
	}

	/** Once more on another implementation after a transport failure, otherwise the exchange fails. */
	private void failed(Exchange exchange, AsyncCallback callback, ServiceLocator locator, Throwable failure,
			boolean mayRebind) {
		Throwable cause = failure instanceof CompletionException && failure.getCause() != null ? failure.getCause() : failure;
		if (mayRebind && cause instanceof DdsrException ddsr && ddsr.isTransportFailure()) {
			// the rebind asks DDSR, which may wait: not on the thread of the transport
			blocking.execute(() -> {
				boolean rebound;
				try {
					rebound = locator instanceof TrackedServiceLocator tracked && tracked.rebind(true);
				} catch (RuntimeException e) {
					rebound = false;
				}
				if (!rebound) {
					endpoint.forget(locator);
				}
				call(exchange, callback, false, false);
			});
			return;
		}
		if (cause instanceof DdsrServiceUnavailableException) {
			endpoint.forget(locator);
		}
		DdsrEndpoint.fail(exchange, cause);
		callback.done(false);
	}

	/** Collects the elements of a stream until it completes. */
	private static final class Collector implements Flow.Subscriber<Object> {

		private final Consumer<List<Object>> done;
		private final Consumer<Throwable> failed;
		private final List<Object> elements = new ArrayList<>();

		Collector(Consumer<List<Object>> done, Consumer<Throwable> failed) {
			this.done = done;
			this.failed = failed;
		}

		@Override
		public void onSubscribe(Flow.Subscription subscription) {
			subscription.request(Long.MAX_VALUE);
		}

		@Override
		public synchronized void onNext(Object element) {
			elements.add(element);
		}

		@Override
		public void onError(Throwable failure) {
			failed.accept(failure);
		}

		@Override
		public synchronized void onComplete() {
			done.accept(List.copyOf(elements));
		}
	}
}
