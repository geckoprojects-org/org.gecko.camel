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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.apache.camel.spi.DataFormatResolver;
import org.apache.camel.spi.LanguageResolver;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;
import org.osgi.framework.Filter;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.osgi.util.tracker.ServiceTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs one flow per factory configuration. The flow arrives as XMI text (property {@code flow}), e.g.
 * from the configurations of the flow's feature. The executor waits until every component, language
 * and data format the flow uses is registered (camel-core-osgi registers a resolver service per
 * bundle), and every model it names is known to the EMF resource set factory,
 * then starts the routes in an OsgiDefaultCamelContext of its own. Waiting happens on a thread of the
 * flow, not in the activation.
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

		@AttributeDefinition(description = "Seconds to wait for the components, languages and data formats of the flow")
		long readiness_timeout() default 120;
	}

	private BundleContext bundleContext;
	private Flow flow;
	private long timeoutSeconds;
	private Thread runner;
	private volatile CamelContext context;
	private volatile boolean stopped;

	@Activate
	void activate(BundleContext bundleContext, Config config) throws IOException {
		this.bundleContext = bundleContext;
		this.flow = FlowXmi.fromXmi(config.flow());
		this.timeoutSeconds = config.readiness_timeout();
		runner = new Thread(this::run, "flow-" + flow.getId());
		runner.setDaemon(true);
		runner.start();
	}

	@Deactivate
	void deactivate() throws Exception {
		stopped = true;
		runner.interrupt();
		runner.join(TimeUnit.SECONDS.toMillis(10));
		CamelContext c = context;
		if (c != null) {
			c.close();
			LOG.info("Flow {} {} stopped", flow.getId(), flow.getVersion());
		}
	}

	private void run() {
		long start = System.nanoTime();
		List<FunctionalRequirement> requirements = FunctionalRequirement.of(flow);
		List<ServiceTracker<?, ?>> trackers = new ArrayList<>();
		try {
			for (FunctionalRequirement r : requirements) {
				ServiceTracker<?, ?> tracker = new ServiceTracker<>(bundleContext, filter(r), null);
				tracker.open();
				trackers.add(tracker);
			}
			long deadline = start + TimeUnit.SECONDS.toNanos(timeoutSeconds);
			List<String> missing = new ArrayList<>();
			for (int i = 0; i < requirements.size(); i++) {
				long left = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime());
				if (trackers.get(i).waitForService(Math.max(1, left)) == null) {
					FunctionalRequirement r = requirements.get(i);
					missing.add(r.namespace() + " " + r.name() + " (" + r.usage() + ")");
				}
			}
			if (!missing.isEmpty()) {
				LOG.error("Flow {} {} not started: not present after {} s: {}", flow.getId(), flow.getVersion(),
						timeoutSeconds, missing);
				return;
			}
			long ready = System.nanoTime();
			CamelContext c = new OsgiDefaultCamelContext(bundleContext);
			FlowRoutes.configure(c, flow);
			c.addRoutes(new FlowRoutes(flow));
			if (stopped) {
				c.close();
				return;
			}
			context = c;
			c.start();
			LOG.info("Flow {} {} started: {} routes, requirements present after {} ms, started after {} ms",
					flow.getId(), flow.getVersion(), c.getRoutes().size(),
					TimeUnit.NANOSECONDS.toMillis(ready - start), TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			LOG.error("Flow {} {} failed to start", flow.getId(), flow.getVersion(), e);
		} finally {
			trackers.forEach(ServiceTracker::close);
		}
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
}
