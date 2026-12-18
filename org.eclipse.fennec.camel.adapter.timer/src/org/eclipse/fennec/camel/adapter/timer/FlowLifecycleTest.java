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
package org.eclipse.fennec.camel.adapter.timer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Dictionary;
import java.util.Hashtable;
import java.util.concurrent.TimeUnit;

import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowFactory;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.SetBody;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.eclipse.fennec.camel.flow.runtime.FlowStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.condition.Condition;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;
import org.osgi.util.tracker.ServiceTracker;

/**
 * The flow executor on the target platform: a timer flow as factory configuration runs, shows its
 * status and its condition, is replaced by a new version, and stops with its configuration.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class FlowLifecycleTest {

	private static final String PID = "org.eclipse.fennec.camel.flow.executor";

	private Configuration configuration;

	@AfterEach
	void deleteConfiguration() throws Exception {
		if (configuration != null) {
			configuration.delete();
		}
	}

	private static String flow(String version) throws Exception {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("gate-ticker");
		flow.setVersion(version);
		Route route = f.createRoute();
		route.setId("tick");
		Endpoint timer = f.createEndpoint();
		timer.setScheme("timer");
		timer.setPath("gate-ticker");
		Property period = f.createProperty();
		period.setName("period");
		period.setValue("100");
		timer.getParameters().add(period);
		route.setFrom(timer);
		SetBody body = f.createSetBody();
		Expression expression = f.createExpression();
		expression.setLanguage("simple");
		expression.setText("tick ${date:now:HH:mm:ss}");
		body.setExpression(expression);
		route.getSteps().add(body);
		flow.getRoutes().add(route);
		return FlowXmi.toXmi(flow);
	}

	private static <T> T await(BundleContext context, Class<T> type, String filter) throws Exception {
		ServiceTracker<T, T> tracker = new ServiceTracker<>(context,
				FrameworkUtil.createFilter("(&(objectClass=" + type.getName() + ")" + filter + ")"), null);
		tracker.open();
		try {
			return tracker.waitForService(TimeUnit.SECONDS.toMillis(30));
		} finally {
			tracker.close();
		}
	}

	private void configure(String xmi) throws Exception {
		Dictionary<String, Object> properties = new Hashtable<>();
		properties.put("flow", xmi);
		configuration.update(properties);
	}

	@Test
	void runsReplacesAndStops(@InjectBundleContext BundleContext context,
			@InjectService ConfigurationAdmin configurationAdmin) throws Exception {
		configuration = configurationAdmin.getFactoryConfiguration(PID, "gate-ticker", "?");
		configure(flow("1.0.0"));

		FlowStatus running = await(context, FlowStatus.class,
				"(flow.id=gate-ticker)(flow.version=1.0.0)(flow.state=RUNNING)");
		assertNotNull(running, "flow 1.0.0 not running");
		assertEquals(FlowState.RUNNING, running.getState());
		assertNotNull(await(context, Condition.class,
				"(osgi.condition.id=" + FlowStatus.conditionId("gate-ticker") + ")(flow.version=1.0.0)"),
				"no condition for the running flow");

		configure(flow("2.0.0"));
		FlowStatus replaced = await(context, FlowStatus.class,
				"(flow.id=gate-ticker)(flow.version=2.0.0)(flow.state=RUNNING)");
		assertNotNull(replaced, "flow 2.0.0 not running");
		assertNotNull(await(context, Condition.class,
				"(osgi.condition.id=" + FlowStatus.conditionId("gate-ticker") + ")(flow.version=2.0.0)"));

		configuration.delete();
		configuration = null;
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
		while (System.nanoTime() < deadline && context.getServiceReference(FlowStatus.class) != null) {
			Thread.sleep(50);
		}
		assertNull(context.getServiceReference(FlowStatus.class), "status still registered after the configuration went");
		assertNull(context.getServiceReferences(Condition.class,
				"(osgi.condition.id=" + FlowStatus.conditionId("gate-ticker") + ")").stream().findFirst().orElse(null));
	}
}
