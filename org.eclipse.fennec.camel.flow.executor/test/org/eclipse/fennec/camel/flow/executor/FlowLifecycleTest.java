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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import org.apache.camel.CamelContext;
import org.apache.camel.ServiceStatus;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowFactory;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.To;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;
import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The life of a flow without OSGi: the requirements are names the test makes present or absent, the
 * contexts plain Camel contexts.
 */
class FlowLifecycleTest {

	private static final FlowFactory F = FlowFactory.eINSTANCE;
	private static final Duration LONG = Duration.ofSeconds(30);

	/** The requirements present now, by name (timer, direct ...). */
	private final Set<String> present = ConcurrentHashMap.newKeySet();
	private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
	private final List<Status> statuses = new CopyOnWriteArrayList<>();
	private final List<CamelContext> contexts = new CopyOnWriteArrayList<>();
	private FlowLifecycle lifecycle;

	@BeforeEach
	void create() {
		RequirementWatch.Factory watches = (requirements, onChange) -> {
			listeners.add(onChange);
			return new RequirementWatch() {
				@Override
				public List<FunctionalRequirement> missing() {
					return requirements.stream().filter(r -> !present.contains(r.name())).toList();
				}

				@Override
				public void close() {
					listeners.remove(onChange);
				}
			};
		};
		lifecycle = new FlowLifecycle("test", watches, f -> {
			CamelContext c = new DefaultCamelContext();
			contexts.add(c);
			return c;
		}, statuses::add);
	}

	@AfterEach
	void close() throws InterruptedException {
		lifecycle.close();
	}

	private void arrive(String name) {
		present.add(name);
		listeners.forEach(Runnable::run);
	}

	private void leave(String name) {
		present.remove(name);
		listeners.forEach(Runnable::run);
	}

	/** timer:tick (every 50 ms) to direct:ticker-<version>: a flow that needs timer and direct. */
	private static Flow flow(String version) {
		Flow flow = F.createFlow();
		flow.setId("ticker");
		flow.setVersion(version);
		Route route = F.createRoute();
		route.setId("tick");
		Endpoint timer = F.createEndpoint();
		timer.setScheme("timer");
		timer.setPath("tick");
		Property period = F.createProperty();
		period.setName("period");
		period.setValue("50");
		timer.getParameters().add(period);
		route.setFrom(timer);
		To to = F.createTo();
		Endpoint out = F.createEndpoint();
		out.setScheme("direct");
		out.setPath("ticker-" + version);
		to.setEndpoint(out);
		route.getSteps().add(to);
		flow.getRoutes().add(route);
		return flow;
	}

	private Status await(Predicate<Status> condition) throws InterruptedException {
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
		while (System.nanoTime() < deadline) {
			Status s = lifecycle.status();
			if (s != null && condition.test(s)) {
				return s;
			}
			Thread.sleep(10);
		}
		throw new AssertionError("status not reached, last: " + lifecycle.status() + ", all: " + statuses);
	}

	private Status await(FlowState state) throws InterruptedException {
		return await(s -> s.state() == state);
	}

	private void start(Flow flow, Duration timeout) throws Exception {
		lifecycle.start(FlowXmi.toXmi(flow), flow, timeout);
	}

	@Test
	void waitsThenRuns() throws Exception {
		start(flow("1.0.0"), LONG);
		Status waiting = await(FlowState.WAITING);
		assertEquals(List.of("camel.component timer (route tick, from)", "camel.component direct (route tick, To)"),
				waiting.missing());
		arrive("timer");
		assertEquals(List.of("camel.component direct (route tick, To)"), await(s -> s.missing().size() == 1).missing());
		arrive("direct");
		Status running = await(FlowState.RUNNING);
		assertEquals("ticker", running.flowId());
		assertEquals("1.0.0", running.flowVersion());
		assertTrue(running.missing().isEmpty());
		assertEquals(ServiceStatus.Started, contexts.get(0).getStatus());
	}

	@Test
	void failsAfterTheTimeoutAndStillStartsWhenTheRequirementsCome() throws Exception {
		present.add("direct");
		start(flow("1.0.0"), Duration.ofMillis(100));
		Status failed = await(FlowState.FAILED);
		assertEquals("not present after 0 s", failed.failure());
		assertEquals(List.of("camel.component timer (route tick, from)"), failed.missing());
		assertTrue(contexts.isEmpty(), "no context while requirements are missing");
		arrive("timer");
		await(FlowState.RUNNING);
	}

	@Test
	void stopsWhenARequirementGoesAndRunsAgainWhenItIsBack() throws Exception {
		present.addAll(List.of("timer", "direct"));
		start(flow("1.0.0"), LONG);
		await(FlowState.RUNNING);
		leave("timer");
		assertEquals(List.of("camel.component timer (route tick, from)"), await(FlowState.WAITING).missing());
		assertEquals(ServiceStatus.Stopped, contexts.get(0).getStatus());
		arrive("timer");
		await(FlowState.RUNNING);
		assertEquals(2, contexts.size(), "a new context after the requirement came back");
		assertEquals(ServiceStatus.Started, contexts.get(1).getStatus());
	}

	@Test
	void newVersionReplacesTheFlow() throws Exception {
		present.addAll(List.of("timer", "direct"));
		Flow v1 = flow("1.0.0");
		start(v1, LONG);
		await(FlowState.RUNNING);
		Flow v2 = flow("2.0.0");
		assertTrue(lifecycle.update(FlowXmi.toXmi(v2), v2, LONG));
		Status running = await(s -> s.state() == FlowState.RUNNING && "2.0.0".equals(s.flowVersion()));
		assertNotNull(running);
		assertEquals(2, contexts.size());
		assertEquals(ServiceStatus.Stopped, contexts.get(0).getStatus(), "the old version is stopped");
		assertEquals(ServiceStatus.Started, contexts.get(1).getStatus());
		assertTrue(contexts.get(1).hasEndpoint("direct://ticker-2.0.0") != null);
	}

	@Test
	void sameConfigurationChangesNothing() throws Exception {
		present.addAll(List.of("timer", "direct"));
		Flow v1 = flow("1.0.0");
		start(v1, LONG);
		await(FlowState.RUNNING);
		assertFalse(lifecycle.update(FlowXmi.toXmi(v1), FlowXmi.fromXmi(FlowXmi.toXmi(v1)), LONG));
		Thread.sleep(100);
		assertEquals(1, contexts.size());
		assertEquals(ServiceStatus.Started, contexts.get(0).getStatus());
	}

	@Test
	void routesCamelRefusesMakeTheFlowFail() throws Exception {
		Flow flow = flow("1.0.0");
		// no component "nowhere" in a plain Camel context
		flow.getRoutes().get(0).getFrom().setScheme("nowhere");
		present.addAll(List.of("nowhere", "direct"));
		start(flow, LONG);
		Status failed = await(FlowState.FAILED);
		assertNotNull(failed.failure());
		assertTrue(failed.failure().contains("nowhere"), failed.failure());
		assertEquals(ServiceStatus.Stopped, contexts.get(0).getStatus());
	}

	@Test
	void closeStopsTheFlow() throws Exception {
		present.addAll(List.of("timer", "direct"));
		start(flow("1.0.0"), LONG);
		await(FlowState.RUNNING);
		lifecycle.close();
		assertEquals(FlowState.STOPPED, lifecycle.status().state());
		assertEquals(ServiceStatus.Stopped, contexts.get(0).getStatus());
		List<FlowState> states = new ArrayList<>(statuses.stream().map(Status::state).toList());
		assertEquals(List.of(FlowState.RUNNING, FlowState.STOPPED), states);
	}

	@Test
	void closeWhileWaitingDoesNotWaitForTheTimeout() throws Exception {
		start(flow("1.0.0"), LONG);
		await(FlowState.WAITING);
		long begin = System.nanoTime();
		lifecycle.close();
		assertClosedQuickly(begin);
	}

	@Test
	void closeAfterTheRequirementsWentDoesNotWaitForTheTimeout() throws Exception {
		// an undeployed feature: its bundles go first, then the configuration of the flow
		present.addAll(List.of("timer", "direct"));
		start(flow("1.0.0"), LONG);
		await(FlowState.RUNNING);
		leave("timer");
		await(FlowState.WAITING);
		long begin = System.nanoTime();
		lifecycle.close();
		assertClosedQuickly(begin);
		assertEquals(FlowState.STOPPED, lifecycle.status().state());
	}

	private static void assertClosedQuickly(long begin) {
		long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - begin);
		assertTrue(millis < 5_000, "close took " + millis + " ms");
	}
}
