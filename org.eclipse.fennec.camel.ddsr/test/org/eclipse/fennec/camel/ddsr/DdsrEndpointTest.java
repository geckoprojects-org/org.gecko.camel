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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Flow;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SubmissionPublisher;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.fennec.services.Delivery;
import org.eclipse.fennec.services.FlavorKind;
import org.eclipse.fennec.services.Parameter;
import org.eclipse.fennec.services.RestFlavor;
import org.eclipse.fennec.services.ServiceException;
import org.eclipse.fennec.services.ServiceFlavor;
import org.eclipse.fennec.services.ServiceImplementation;
import org.eclipse.fennec.services.ServiceInterface;
import org.eclipse.fennec.services.ServiceOperation;
import org.eclipse.fennec.services.ServiceReference;
import org.eclipse.fennec.services.ServicesFactory;
import org.eclipse.fennec.services.client.DdsrException;
import org.eclipse.fennec.services.client.DdsrServiceException;
import org.eclipse.fennec.services.client.DdsrServiceUnavailableException;
import org.eclipse.fennec.services.client.InvokerProvider;
import org.eclipse.fennec.services.client.ServiceInvoker;
import org.eclipse.fennec.services.client.ServiceLocator;
import org.eclipse.fennec.services.client.TrackedServiceLocator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The component ddsr against a DDSR stand-in: one service Light with the operations switchTo (one
 * parameter), dim (two), status (none), beats (a stream) and fail (a declared error).
 */
class DdsrEndpointTest {

	private static final ServicesFactory F = ServicesFactory.eINSTANCE;

	record Call(String operation, Map<String, Object> arguments) {
	}

	/** A locator; tracked, it rebinds to the second reference. */
	static final class Locator implements TrackedServiceLocator {
		private final ServiceImplementation implementation;
		private ServiceReference reference;
		final AtomicInteger rebinds = new AtomicInteger();

		Locator(ServiceImplementation implementation, String id) {
			this.implementation = implementation;
			this.reference = reference(id);
		}

		private static ServiceReference reference(String id) {
			ServiceReference r = F.createServiceReference();
			r.setId(id);
			return r;
		}

		public ServiceReference reference() { return reference; }
		public ServiceImplementation implementation() { return implementation; }
		public Optional<RestFlavor> restFlavor() { return Optional.empty(); }
		public Optional<URI> urlFor(String operationName) { return Optional.empty(); }
		public State state() { return State.LIVE; }
		public String interfaceName() { return "Light"; }
		public String filter() { return null; }

		public boolean rebind(boolean excludeCurrent) {
			rebinds.incrementAndGet();
			reference = reference("light-2");
			return true;
		}
	}

	private final List<Call> calls = new CopyOnWriteArrayList<>();
	private final AtomicInteger transportFailures = new AtomicInteger();
	private final AtomicInteger lookups = new AtomicInteger();
	private volatile boolean available = true;
	private volatile Function<Call, Object> answer = call -> call.arguments().get("on");
	private final List<SubmissionPublisher<Object>> streams = new CopyOnWriteArrayList<>();
	private ServiceImplementation light;
	private CamelContext context;
	private ProducerTemplate template;

	private static Parameter parameter(String name, Object type) {
		Parameter p = F.createParameter();
		p.setName(name);
		p.setUpperBound(1);
		if (type instanceof String t) {
			p.setType(t);
		} else {
			p.setEType(EcorePackage.Literals.EINT);
		}
		return p;
	}

	private static ServiceOperation operation(String name, Parameter returned, Parameter... parameters) {
		ServiceOperation op = F.createServiceOperation();
		op.setName(name);
		op.getParameters().addAll(List.of(parameters));
		op.setReturnValue(returned);
		return op;
	}

	private static Parameter returns(String type, Delivery delivery) {
		Parameter p = parameter("result", type);
		p.setDelivery(delivery);
		return p;
	}

	private final ServiceInvoker invoker = new ServiceInvoker() {
		@Override
		public Object invoke(ServiceLocator locator, String operationName, Map<String, Object> args) {
			Call call = new Call(operationName, args);
			calls.add(call);
			if (transportFailures.getAndUpdate(n -> Math.max(0, n - 1)) > 0) {
				throw DdsrException.transport("connection refused", null);
			}
			if ("fail".equals(operationName)) {
				ServiceException declared = F.createServiceException();
				declared.setName("TooDark");
				throw new DdsrServiceException("too dark", declared, 409);
			}
			return answer.apply(call);
		}

		@Override
		public boolean carriesStreams() {
			return true;
		}

		@Override
		public Flow.Publisher<Object> invokeStream(ServiceLocator locator, String operationName, Map<String, Object> args) {
			calls.add(new Call(operationName, args));
			SubmissionPublisher<Object> publisher = new SubmissionPublisher<>();
			streams.add(publisher);
			return publisher;
		}
	};

	@BeforeEach
	void start() throws Exception {
		ServiceInterface si = F.createServiceInterface();
		si.setName("Light");
		si.getOperations().add(operation("switchTo", returns("boolean", Delivery.VALUE), parameter("on", "boolean")));
		si.getOperations().add(operation("dim", returns("int", Delivery.VALUE), parameter("level", 0), parameter("seconds", "long")));
		si.getOperations().add(operation("status", returns("string", Delivery.VALUE)));
		si.getOperations().add(operation("beats", returns("string", Delivery.STREAM), parameter("every", "int")));
		si.getOperations().add(operation("fail", null));
		light = F.createServiceImplementation();
		light.getServiceInterfaces().add(si);
		ServiceFlavor rest = F.createRestFlavor();
		rest.setKind(FlavorKind.REST);
		light.getFlavors().add(rest);
		Ddsr ddsr = new Ddsr() {
			@Override
			public ServiceLocator locate(String interfaceName, String filter) {
				lookups.incrementAndGet();
				if (!available || !"Light".equals(interfaceName)) {
					throw new DdsrServiceUnavailableException(interfaceName, null, false);
				}
				return new Locator(light, "light-1");
			}

			@Override
			public ServiceInvoker invoker(ServiceLocator locator, boolean streams) {
				return invoker;
			}
		};
		context = new DefaultCamelContext();
		context.addComponent(DdsrComponent.SCHEME, new DdsrComponent(ddsr));
		context.start();
		template = context.createProducerTemplate();
	}

	@AfterEach
	void stop() throws Exception {
		context.close();
	}

	@Test
	void oneParameter_takesTheBody_convertedToItsType() {
		Exchange out = template.request("ddsr:Light/switchTo", e -> e.getMessage().setBody("true"));
		assertNull(out.getException());
		assertEquals(Boolean.TRUE, out.getMessage().getBody());
		assertEquals(Map.of("on", Boolean.TRUE), calls.get(0).arguments());
		assertEquals("light-1", out.getMessage().getHeader(DdsrEndpoint.REFERENCE));
	}

	@Test
	void severalParameters_fromSimpleExpressions() {
		answer = call -> ((Integer) call.arguments().get("level")) * 2;
		Exchange out = template.request("ddsr:Light/dim?arg.level=${header.level}&arg.seconds=${header.seconds}", e -> {
			e.getMessage().setHeader("level", "21");
			e.getMessage().setHeader("seconds", 3);
		});
		assertNull(out.getException());
		assertEquals(42, out.getMessage().getBody());
		assertEquals(Map.of("level", 21, "seconds", 3L), calls.get(0).arguments());
	}

	@Test
	void severalParameters_fromAMapBody_andArgumentHeaders() {
		template.request("ddsr:Light/dim", e -> {
			e.getMessage().setBody(Map.of("level", 7));
			e.getMessage().setHeader(DdsrEndpoint.ARGUMENT + "seconds", 2);
		});
		assertEquals(Map.of("level", 7, "seconds", 2L), calls.get(0).arguments());
	}

	@Test
	void aParameterWithoutValue_failsTheExchange() {
		Exchange out = template.request("ddsr:Light/dim", e -> e.getMessage().setBody(Map.of("level", 7)));
		assertInstanceOf(IllegalArgumentException.class, out.getException());
		assertTrue(out.getException().getMessage().contains("no value for the parameter seconds"));
		assertTrue(calls.isEmpty());
	}

	@Test
	void aMappingWithoutParameter_isNamed() {
		Exchange out = template.request("ddsr:Light/switchTo?arg.of=true", e -> {
		});
		assertTrue(out.getException().getMessage().contains("has no parameter of [on]"), out.getException().getMessage());
	}

	@Test
	void anUnknownOperation_namesTheKnownOnes() {
		Exchange out = template.request("ddsr:Light/blink", e -> {
		});
		assertInstanceOf(DdsrException.class, out.getException());
		assertTrue(out.getException().getMessage().contains("has no operation blink [switchTo, dim, status, beats, fail]"));
	}

	@Test
	void noParameters_noBody_resultAsBody() {
		answer = call -> "on";
		assertEquals("on", template.requestBody("ddsr:Light/status", "ignored"));
	}

	@Test
	void withoutResult_theBodyStays() {
		Exchange out = template.request("ddsr:Light/switchTo", e -> e.getMessage().setBody("false"));
		assertEquals(Boolean.FALSE, out.getMessage().getBody());
	}

	@Test
	void aDeclaredError_failsWithItsNameAndStatus() {
		Exchange out = template.request("ddsr:Light/fail", e -> {
		});
		assertInstanceOf(DdsrServiceException.class, out.getException());
		assertEquals("TooDark", out.getMessage().getHeader(DdsrEndpoint.ERROR));
		assertEquals(409, out.getMessage().getHeader(DdsrEndpoint.STATUS));
	}

	@Test
	void aTransportFailure_isCalledOnceMoreAfterTheRebind() {
		transportFailures.set(1);
		Exchange out = template.request("ddsr:Light/switchTo", e -> e.getMessage().setBody(true));
		assertNull(out.getException());
		assertEquals(2, calls.size());
		assertEquals("light-2", out.getMessage().getHeader(DdsrEndpoint.REFERENCE), "called on the implementation it rebound to");
	}

	@Test
	void twoTransportFailures_failTheExchange() {
		transportFailures.set(2);
		Exchange out = template.request("ddsr:Light/switchTo", e -> e.getMessage().setBody(true));
		assertTrue(out.getException() instanceof DdsrException d && d.isTransportFailure());
	}

	@Test
	void noImplementation_failsAndIsLookedUpAgain() {
		available = false;
		CamelExecutionException failed = assertThrows(CamelExecutionException.class,
				() -> template.requestBody("ddsr:Light/switchTo", true));
		assertInstanceOf(DdsrServiceUnavailableException.class, failed.getCause());
		available = true;
		assertEquals(Boolean.TRUE, template.requestBody("ddsr:Light/switchTo", true));
		assertEquals(2, lookups.get());
		template.requestBody("ddsr:Light/switchTo", true);
		assertEquals(2, lookups.get(), "the implementation is kept");
	}

	@Test
	void aStream_asProducer_isCollected() throws Exception {
		Thread feeder = new Thread(() -> {
			while (streams.isEmpty()) {
				Thread.onSpinWait();
			}
			SubmissionPublisher<Object> s = streams.get(0);
			while (s.getNumberOfSubscribers() == 0) {
				Thread.onSpinWait();
			}
			s.submit("a");
			s.submit("b");
			s.close();
		});
		feeder.start();
		Object body = template.requestBody("ddsr:Light/beats?arg.every=5", (Object) null);
		feeder.join(5000);
		assertEquals(List.of("a", "b"), body);
		assertEquals(Map.of("every", 5), calls.get(0).arguments());
	}

	@Test
	void aStream_asConsumer_everyElementAnExchange_andSubscribesAgain() throws Exception {
		BlockingQueue<Object> received = new LinkedBlockingQueue<>();
		context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("ddsr:Light/beats?arg.every=1&reconnectDelay=50").process(e -> received.add(e.getMessage().getBody()));
			}
		});
		SubmissionPublisher<Object> first = awaitStream(0);
		first.submit("one");
		first.submit("two");
		assertEquals("one", received.poll(5, TimeUnit.SECONDS));
		assertEquals("two", received.poll(5, TimeUnit.SECONDS));
		first.close();
		SubmissionPublisher<Object> second = awaitStream(1);
		second.submit("three");
		assertEquals("three", received.poll(5, TimeUnit.SECONDS));
	}

	@Test
	void anInvalidPath_isRefused() {
		assertThrows(Exception.class, () -> context.getEndpoint("ddsr:Light"));
		assertThrows(Exception.class, () -> context.getEndpoint("ddsr:Light/a/b"));
	}

	@Test
	void theInvokerOfTheFirstAnnouncedFlavorThisRuntimeSpeaks() {
		ServiceFlavor mqtt = F.createRestFlavor(); // the kind is what counts
		mqtt.setKind(FlavorKind.MQTT);
		light.getFlavors().add(0, mqtt);
		InvokerProvider restOnly = new InvokerProvider() {
			public ServiceInvoker invokerFor(FlavorKind kind) {
				return kind == FlavorKind.REST ? invoker : null;
			}

			public Set<FlavorKind> flavors() {
				return Set.of(FlavorKind.REST);
			}
		};
		OsgiDdsr ddsr = new OsgiDdsr(null, restOnly);
		Locator locator = new Locator(light, "light-1");
		assertEquals(invoker, ddsr.invoker(locator, false));
		light.getFlavors().remove(1);
		DdsrException none = assertThrows(DdsrException.class, () -> ddsr.invoker(locator, false));
		assertTrue(none.getMessage().contains("[MQTT]"), none.getMessage());
	}

	private SubmissionPublisher<Object> awaitStream(int index) throws InterruptedException {
		long until = System.currentTimeMillis() + 5000;
		while (streams.size() <= index || streams.get(index).getNumberOfSubscribers() == 0) {
			if (System.currentTimeMillis() > until) {
				throw new AssertionError("no subscription " + index + " " + new ArrayList<>(calls));
			}
			Thread.sleep(10);
		}
		return streams.get(index);
	}
}
