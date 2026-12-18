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

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.apache.camel.spi.DataFormatResolver;
import org.apache.camel.spi.LanguageResolver;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;
import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.eclipse.fennec.camel.flow.runtime.FlowStatus;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.Filter;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.condition.Condition;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.osgi.util.tracker.ServiceTracker;
import org.osgi.util.tracker.ServiceTrackerCustomizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs one flow per factory configuration. The flow arrives as XMI text (property {@code flow}), e.g.
 * from the configurations of the flow's feature. Its life is a {@link FlowLifecycle}: the flow starts
 * when every component, language and data format it uses is registered (camel-core-osgi registers a
 * resolver service per bundle) and every model it names is known to the EMF resource set factory;
 * it stops when one of them goes, and starts again when it is back. A changed configuration replaces
 * only this flow.
 * <p>
 * For every flow the executor registers a {@link FlowStatus} whose service properties follow the
 * state, and while the flow runs a {@link Condition} with the id {@link FlowStatus#conditionId(String)}.
 */
@Designate(ocd = FlowExecutor.Config.class, factory = true)
@Component(name = FlowExecutor.PID, configurationPolicy = ConfigurationPolicy.REQUIRE)
public class FlowExecutor {

	public static final String PID = "org.eclipse.fennec.camel.flow.executor";

	private static final Logger LOG = LoggerFactory.getLogger(FlowExecutor.class);

	/** By name: the executor does not use the EMF OSGi API itself. */
	private static final String RESOURCE_SET_FACTORY = "org.eclipse.fennec.emf.osgi.ResourceSetFactory";

	@ObjectClassDefinition(name = "Fennec Camel flow", description = "A flow run by the executor")
	public @interface Config {

		@AttributeDefinition(description = "The flow as XMI text")
		String flow();

		@AttributeDefinition(description = "Seconds to wait for the components, languages, data formats and models of the flow before it counts as FAILED")
		long readiness_timeout() default 120;
	}

	private BundleContext bundleContext;
	private FlowLifecycle lifecycle;
	private final LiveStatus liveStatus = new LiveStatus();
	private ServiceRegistration<FlowStatus> statusRegistration;
	private ServiceRegistration<Condition> conditionRegistration;
	private boolean deactivated;

	@Activate
	void activate(BundleContext bundleContext, Config config) throws IOException {
		this.bundleContext = bundleContext;
		Flow flow = FlowXmi.fromXmi(config.flow());
		lifecycle = new FlowLifecycle(flow.getId(), this::watch, f -> new OsgiDefaultCamelContext(bundleContext),
				this::publish);
		lifecycle.start(config.flow(), flow, Duration.ofSeconds(config.readiness_timeout()));
	}

	/**
	 * A changed configuration: the lifecycle replaces the flow, or keeps it if nothing changed.
	 */
	@Modified
	void modified(Config config) throws IOException {
		Flow flow = FlowXmi.fromXmi(config.flow());
		if (!lifecycle.update(config.flow(), flow, Duration.ofSeconds(config.readiness_timeout()))) {
			LOG.debug("Flow {} {}: configuration unchanged", flow.getId(), flow.getVersion());
		}
	}

	@Deactivate
	void deactivate() throws InterruptedException {
		lifecycle.close();
		synchronized (this) {
			deactivated = true;
			unregister(conditionRegistration);
			conditionRegistration = null;
			unregister(statusRegistration);
			statusRegistration = null;
		}
	}

	/**
	 * A new status of the flow (on the thread of the flow): service properties and condition follow.
	 */
	private synchronized void publish(Status status) {
		if (deactivated) {
			return;
		}
		liveStatus.current = status;
		Dictionary<String, Object> properties = new Hashtable<>();
		properties.put(FlowStatus.FLOW_ID, status.flowId());
		if (status.flowVersion() != null) {
			properties.put(FlowStatus.FLOW_VERSION, status.flowVersion());
		}
		properties.put(FlowStatus.FLOW_STATE, status.state().name());
		if (status.state() != FlowState.RUNNING && conditionRegistration != null) {
			unregister(conditionRegistration);
			conditionRegistration = null;
		}
		if (statusRegistration == null) {
			statusRegistration = bundleContext.registerService(FlowStatus.class, liveStatus, properties);
		} else {
			statusRegistration.setProperties(properties);
		}
		if (status.state() == FlowState.RUNNING) {
			Dictionary<String, Object> condition = new Hashtable<>();
			condition.put(Condition.CONDITION_ID, FlowStatus.conditionId(status.flowId()));
			condition.put(FlowStatus.FLOW_ID, status.flowId());
			if (status.flowVersion() != null) {
				condition.put(FlowStatus.FLOW_VERSION, status.flowVersion());
			}
			if (conditionRegistration == null) {
				conditionRegistration = bundleContext.registerService(Condition.class, Condition.INSTANCE, condition);
			} else {
				// replaced by a new version that runs at once: the condition follows the flow
				conditionRegistration.setProperties(condition);
			}
		}
	}

	private static void unregister(ServiceRegistration<?> registration) {
		if (registration != null) {
			try {
				registration.unregister();
			} catch (IllegalStateException e) {
				// already gone with the bundle
			}
		}
	}

	/**
	 * Watches the requirements with a service tracker each. Counts its own services: the tracker
	 * counts a service only after addingService, but the lifecycle may ask before.
	 */
	private RequirementWatch watch(List<FunctionalRequirement> requirements, Runnable onChange) {
		List<ServiceTracker<Object, ServiceReference<Object>>> trackers = new ArrayList<>();
		List<AtomicInteger> present = new ArrayList<>();
		try {
			for (FunctionalRequirement r : requirements) {
				AtomicInteger count = new AtomicInteger();
				present.add(count);
				ServiceTracker<Object, ServiceReference<Object>> tracker = new ServiceTracker<>(bundleContext, filter(r),
						new ServiceTrackerCustomizer<Object, ServiceReference<Object>>() {
							@Override
							public ServiceReference<Object> addingService(ServiceReference<Object> reference) {
								count.incrementAndGet();
								onChange.run();
								return reference;
							}

							@Override
							public void modifiedService(ServiceReference<Object> reference, ServiceReference<Object> service) {
								// the filter matched and still matches
							}

							@Override
							public void removedService(ServiceReference<Object> reference, ServiceReference<Object> service) {
								count.decrementAndGet();
								onChange.run();
							}
						});
				trackers.add(tracker);
			}
		} catch (InvalidSyntaxException e) {
			throw new IllegalArgumentException(e.getMessage(), e);
		}
		trackers.forEach(ServiceTracker::open);
		return new RequirementWatch() {
			@Override
			public List<FunctionalRequirement> missing() {
				List<FunctionalRequirement> missing = new ArrayList<>();
				for (int i = 0; i < requirements.size(); i++) {
					if (present.get(i).get() <= 0) {
						missing.add(requirements.get(i));
					}
				}
				return missing;
			}

			@Override
			public void close() {
				trackers.forEach(ServiceTracker::close);
			}
		};
	}

	private Filter filter(FunctionalRequirement r) throws InvalidSyntaxException {
		String filter = switch (r.namespace()) {
		case FunctionalRequirement.COMPONENT -> service(ComponentResolver.class.getName(), "component", r.name());
		case FunctionalRequirement.LANGUAGE -> service(LanguageResolver.class.getName(), "language", r.name());
		case FunctionalRequirement.DATAFORMAT -> service(DataFormatResolver.class.getName(), "dataformat", r.name());
		// a model: the resource set factory of Fennec EMF OSGi knows it (the emf data format uses it)
		case FunctionalRequirement.MODEL -> service(RESOURCE_SET_FACTORY, "emf.nsURI", r.name());
		default -> throw new IllegalArgumentException("Unknown requirement " + r);
		};
		return FrameworkUtil.createFilter(filter);
	}

	private static String service(String type, String key, String value) {
		return "(&(" + Constants.OBJECTCLASS + "=" + type + ")(" + key + "=" + value + "))";
	}

	/**
	 * The registered FlowStatus: always the latest status of the flow.
	 */
	private static final class LiveStatus implements FlowStatus {

		private volatile Status current;

		@Override
		public String getFlowId() {
			return current.getFlowId();
		}

		@Override
		public String getFlowVersion() {
			return current.getFlowVersion();
		}

		@Override
		public FlowState getState() {
			return current.getState();
		}

		@Override
		public Instant getSince() {
			return current.getSince();
		}

		@Override
		public List<String> getMissing() {
			return current.getMissing();
		}

		@Override
		public String getFailure() {
			return current.getFailure();
		}
	}
}
