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
package org.eclipse.fennec.camel.flow.executor;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;

import org.apache.camel.CamelContext;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;
import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The life of one configured flow, without OSGi: it waits for the requirements of the flow, starts
 * its routes in a Camel context of their own as soon as all are present, stops them when one goes
 * and starts them again when it is back. A new configuration replaces the flow (old context closed,
 * new one started); the same configuration again changes nothing.
 * <p>
 * Requirements that do not arrive within the readiness timeout make the flow FAILED; it still starts
 * when they come later. A flow Camel refuses to start is FAILED until its requirements change or a
 * new configuration comes.
 * <p>
 * Every change of state happens on the one thread of the flow, in order; the listener hears each new
 * status there.
 */
final class FlowLifecycle {

	private static final Logger LOG = LoggerFactory.getLogger(FlowLifecycle.class);

	private final RequirementWatch.Factory watches;
	private final Function<Flow, CamelContext> contexts;
	private final Consumer<Status> listener;
	private final ScheduledThreadPoolExecutor thread;

	// the configuration as last handed in (any thread)
	private String configuredXmi;
	private Duration configuredTimeout;

	// only on the thread of the flow
	private Flow flow;
	private Duration timeout;
	private RequirementWatch watch;
	private int generation;
	private CamelContext context;
	private ScheduledFuture<?> timeoutTask;
	private long waitingSince;
	private boolean closed;
	private volatile Status status;

	FlowLifecycle(String name, RequirementWatch.Factory watches, Function<Flow, CamelContext> contexts,
			Consumer<Status> listener) {
		this.watches = watches;
		this.contexts = contexts;
		this.listener = listener;
		this.thread = new ScheduledThreadPoolExecutor(1, r -> {
			Thread t = new Thread(r, "flow-" + name);
			t.setDaemon(true);
			return t;
		});
		// a pending readiness timeout must not keep the thread alive after close: a cancelled one leaves
		// the queue, and one not yet cancelled is dropped on shutdown
		thread.setRemoveOnCancelPolicy(true);
		thread.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
	}

	/**
	 * Begins the life of the flow.
	 */
	synchronized void start(String xmi, Flow flow, Duration timeout) {
		configuredXmi = xmi;
		configuredTimeout = timeout;
		run(() -> begin(flow, timeout));
	}

	/**
	 * A new configuration: replaces the flow if the flow or the timeout differ.
	 *
	 * @return whether the flow is replaced
	 */
	synchronized boolean update(String xmi, Flow flow, Duration timeout) {
		if (Objects.equals(configuredXmi, xmi) && Objects.equals(configuredTimeout, timeout)) {
			return false;
		}
		configuredXmi = xmi;
		configuredTimeout = timeout;
		run(() -> {
			Flow old = this.flow;
			end();
			if (old != null && old.getId().equals(flow.getId()) && Objects.equals(old.getVersion(), flow.getVersion())) {
				LOG.warn("Flow {} {} changed without a new version", flow.getId(), flow.getVersion());
			}
			LOG.info("Flow {} {} replaced by {} {}", old == null ? null : old.getId(), old == null ? null : old.getVersion(),
					flow.getId(), flow.getVersion());
			begin(flow, timeout);
		});
		return true;
	}

	/**
	 * Ends the life of the flow: routes stopped, status STOPPED. Waits for the thread of the flow.
	 */
	void close() throws InterruptedException {
		run(() -> {
			end();
			closed = true;
			if (flow != null) {
				publish(FlowState.STOPPED, List.of(), null);
			}
		});
		thread.shutdown();
		if (!thread.awaitTermination(30, TimeUnit.SECONDS)) {
			LOG.warn("Flow {} did not stop within 30 s", flow == null ? null : flow.getId());
			thread.shutdownNow();
		}
	}

	Status status() {
		return status;
	}

	private void run(Runnable task) {
		try {
			thread.execute(task);
		} catch (RejectedExecutionException e) {
			// closed: nothing more to do for this flow
		}
	}

	private void begin(Flow flow, Duration timeout) {
		this.flow = flow;
		this.timeout = timeout;
		int g = ++generation;
		try {
			watch = watches.open(FunctionalRequirement.of(flow), () -> run(() -> {
				if (g == generation) {
					evaluate();
				}
			}));
		} catch (RuntimeException e) {
			LOG.error("Flow {} {}: its requirements cannot be watched", flow.getId(), flow.getVersion(), e);
			publish(FlowState.FAILED, List.of(), "requirements cannot be watched: " + e.getMessage());
			return;
		}
		waitingSince = System.nanoTime();
		List<FunctionalRequirement> missing = watch.missing();
		if (missing.isEmpty()) {
			startRoutes();
		} else {
			waitFor(missing);
		}
	}

	private void end() {
		generation++;
		cancelTimeout();
		stopRoutes();
		if (watch != null) {
			watch.close();
			watch = null;
		}
	}

	/**
	 * A requirement came or went.
	 */
	private void evaluate() {
		if (closed || watch == null) {
			return;
		}
		List<FunctionalRequirement> missing = watch.missing();
		if (context != null) {
			if (!missing.isEmpty()) {
				LOG.warn("Flow {} {}: requirements gone, routes stopped: {}", flow.getId(), flow.getVersion(),
						describe(missing));
				stopRoutes();
				waitingSince = System.nanoTime();
				waitFor(missing);
			}
		} else if (missing.isEmpty()) {
			startRoutes();
		} else if (status.state() == FlowState.FAILED) {
			publish(FlowState.FAILED, describe(missing), status.failure());
		} else {
			publish(FlowState.WAITING, describe(missing), null);
		}
	}

	private void waitFor(List<FunctionalRequirement> missing) {
		publish(FlowState.WAITING, describe(missing), null);
		cancelTimeout();
		int g = generation;
		timeoutTask = thread.schedule(() -> {
			if (g == generation && context == null && status.state() == FlowState.WAITING) {
				List<String> still = describe(watch.missing());
				LOG.error("Flow {} {} not started: not present after {} s: {}", flow.getId(), flow.getVersion(),
						timeout.toSeconds(), still);
				publish(FlowState.FAILED, still, "not present after " + timeout.toSeconds() + " s");
			}
		}, timeout.toMillis(), TimeUnit.MILLISECONDS);
	}

	private void startRoutes() {
		cancelTimeout();
		long ready = System.nanoTime();
		CamelContext c = null;
		try {
			c = contexts.apply(flow);
			FlowRoutes.configure(c, flow);
			c.addRoutes(new FlowRoutes(flow));
			c.start();
			context = c;
			publish(FlowState.RUNNING, List.of(), null);
			LOG.info("Flow {} {} started: {} routes, requirements present after {} ms, started after {} ms",
					flow.getId(), flow.getVersion(), c.getRoutes().size(),
					TimeUnit.NANOSECONDS.toMillis(ready - waitingSince),
					TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - waitingSince));
		} catch (Exception e) {
			if (c != null) {
				try {
					c.close();
				} catch (Exception closing) {
					e.addSuppressed(closing);
				}
			}
			LOG.error("Flow {} {} failed to start", flow.getId(), flow.getVersion(), e);
			publish(FlowState.FAILED, List.of(), String.valueOf(e.getMessage()));
		}
	}

	private void stopRoutes() {
		CamelContext c = context;
		if (c == null) {
			return;
		}
		context = null;
		try {
			c.close();
			LOG.info("Flow {} {} stopped", flow.getId(), flow.getVersion());
		} catch (Exception e) {
			LOG.warn("Flow {} {}: closing the Camel context failed", flow.getId(), flow.getVersion(), e);
		}
	}

	private void cancelTimeout() {
		if (timeoutTask != null) {
			timeoutTask.cancel(false);
			timeoutTask = null;
		}
	}

	private void publish(FlowState state, List<String> missing, String failure) {
		Status last = status;
		if (last != null && last.state() == state && last.missing().equals(missing) && Objects.equals(last.failure(), failure)
				&& last.flowId().equals(flow.getId()) && Objects.equals(last.flowVersion(), flow.getVersion())) {
			return;
		}
		Instant since = last != null && last.state() == state && last.flowId().equals(flow.getId())
				&& Objects.equals(last.flowVersion(), flow.getVersion()) ? last.since() : Instant.now();
		Status next = new Status(flow.getId(), flow.getVersion(), state, since, missing, failure);
		status = next;
		try {
			listener.accept(next);
		} catch (RuntimeException e) {
			LOG.warn("Flow {}: status listener failed", flow.getId(), e);
		}
	}

	private static List<String> describe(List<FunctionalRequirement> requirements) {
		return requirements.stream().map(RequirementWatch.DESCRIBE).toList();
	}
}
