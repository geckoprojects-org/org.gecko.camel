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
package org.eclipse.fennec.camel.flow.deployer.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Arrays;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;
import java.util.function.Supplier;

import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.eclipse.fennec.camel.flow.runtime.FlowStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceReference;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.featurelauncher.runtime.FeatureRuntime;
import org.osgi.service.featurelauncher.runtime.InstalledFeature;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;

/**
 * The executor runtime across updates of its feature, as the deployer applies them through the Feature
 * Runtime: executor-update-1 runs ticker; 2 adds persons with bundles of its own; 3 changes only the
 * persons (new version); 4 removes persons. Ticker, whose bundles and configuration stay, runs
 * without a restart all along.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class ExecutorUpdateTest {

	private static final String DEPLOYER_PID = "org.eclipse.fennec.camel.flow.deployer";
	private static final String DEMO_BUNDLE = "org.eclipse.fennec.camel.demo";
	private static final long TIMEOUT_MS = 60_000;

	private BundleContext bundleContext;
	private Configuration deployer;
	private Path dir;
	private Path features;

	@BeforeEach
	void setUp(@InjectBundleContext BundleContext bundleContext, @InjectService ConfigurationAdmin configurationAdmin)
			throws Exception {
		this.bundleContext = bundleContext;
		features = Path.of(bundleContext.getProperty("executor.features"));
		assertTrue(Files.isRegularFile(features.resolve("executor-update-1.json")),
				"the features of the resolver test in " + features);
		dir = Files.createTempDirectory("executor");
		deployer = configurationAdmin.getConfiguration(DEPLOYER_PID, "?");
		Dictionary<String, Object> properties = new Hashtable<>();
		properties.put("feature", dir.resolve("executor.json").toString());
		properties.put("variables", dir.resolve("variables.json").toString());
		properties.put("repository", bundleContext.getProperty("catalog.repository"));
		properties.put("interval", 200L);
		deployer.update(properties);
	}

	@AfterEach
	void tearDown() throws Exception {
		Files.deleteIfExists(dir.resolve("executor.json"));
		waitFor("the feature removed", () -> installed().isEmpty() ? Boolean.TRUE : null);
		deployer.delete();
	}

	@Test
	void aFlowKeepsRunningWhileTheOthersComeChangeAndGo(@InjectService FeatureRuntime runtime) throws Exception {
		deploy(1);
		FlowStatus ticker = running("ticker", "1.0.0");
		Instant tickerSince = ticker.getSince();
		long tickerService = serviceId("ticker");
		assertFalse(installedBundle(DEMO_BUNDLE), "persons is not there yet");

		deploy(2);
		FlowStatus persons = running("persons", "1.0.0");
		Instant personsSince = persons.getSince();
		assertTrue(installedBundle(DEMO_BUNDLE), "the bundles of persons came with the update");
		assertUnchanged(tickerSince, tickerService, 2);

		deploy(3);
		persons = running("persons", "1.0.1");
		assertNotEquals(personsSince, persons.getSince(), "the changed flow was replaced");
		assertUnchanged(tickerSince, tickerService, 3);

		deploy(4);
		waitFor("persons gone", () -> status("persons") == null ? Boolean.TRUE : null);
		waitFor("the bundles of persons uninstalled", () -> installedBundle(DEMO_BUNDLE) ? null : Boolean.TRUE);
		assertUnchanged(tickerSince, tickerService, 4);

		List<String> ids = installed().stream().map(f -> f.getFeature().getID().toString()).toList();
		assertEquals(List.of("org.geckoprojects.camel.executor:update-test:1.0.4"), ids);
	}

	private void assertUnchanged(Instant tickerSince, long tickerService, int step) throws InvalidSyntaxException {
		FlowStatus ticker = status("ticker");
		assertNotNull(ticker, "ticker after update " + step);
		assertEquals(FlowState.RUNNING, ticker.getState(), "ticker after update " + step);
		assertEquals(tickerSince, ticker.getSince(), "ticker was not restarted by update " + step);
		assertEquals(tickerService, serviceId("ticker"), "the status of ticker is the same service after update " + step);
	}

	private void deploy(int step) throws Exception {
		Path next = dir.resolve("executor.json.next");
		Files.copy(features.resolve("executor-update-" + step + ".json"), next, StandardCopyOption.REPLACE_EXISTING);
		Files.move(next, dir.resolve("executor.json"), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		String version = "1.0." + step;
		waitFor("executor feature " + version, () -> installed().stream()
				.anyMatch(f -> f.getFeature().getID().getVersion().equals(version)) ? Boolean.TRUE : null);
	}

	/** Waits until the flow runs in the version. */
	private FlowStatus running(String flowId, String version) throws InterruptedException {
		return waitFor(flowId + " " + version + " running", () -> {
			FlowStatus s = status(flowId);
			return s != null && s.getState() == FlowState.RUNNING && version.equals(s.getFlowVersion()) ? s : null;
		});
	}

	private List<InstalledFeature> installed() {
		ServiceReference<FeatureRuntime> ref = bundleContext.getServiceReference(FeatureRuntime.class);
		if (ref == null) {
			return List.of();
		}
		FeatureRuntime runtime = bundleContext.getService(ref);
		try {
			return runtime.getInstalledFeatures().stream().filter(f -> !f.isInitialLaunch()).toList();
		} finally {
			bundleContext.ungetService(ref);
		}
	}

	private FlowStatus status(String flowId) {
		try {
			ServiceReference<FlowStatus> ref = reference(flowId);
			return ref == null ? null : bundleContext.getService(ref);
		} catch (InvalidSyntaxException e) {
			throw new IllegalArgumentException(e);
		}
	}

	private long serviceId(String flowId) throws InvalidSyntaxException {
		return (Long) reference(flowId).getProperty("service.id");
	}

	private ServiceReference<FlowStatus> reference(String flowId) throws InvalidSyntaxException {
		return bundleContext.getServiceReferences(FlowStatus.class, "(" + FlowStatus.FLOW_ID + "=" + flowId + ")").stream()
				.findFirst().orElse(null);
	}

	private boolean installedBundle(String bsn) {
		return Arrays.stream(bundleContext.getBundles()).anyMatch(b -> bsn.equals(b.getSymbolicName())
				&& b.getState() != Bundle.UNINSTALLED);
	}

	private static <T> T waitFor(String what, Supplier<T> condition) throws InterruptedException {
		long deadline = System.currentTimeMillis() + TIMEOUT_MS;
		while (System.currentTimeMillis() < deadline) {
			T value = condition.get();
			if (value != null) {
				return value;
			}
			Thread.sleep(100);
		}
		fail("not within " + TIMEOUT_MS + " ms: " + what);
		return null;
	}
}
