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
package org.eclipse.fennec.camel.flow.deployer;

import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.featurelauncher.runtime.FeatureRuntime;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

/**
 * Deploys the feature of an executor (all its flows, see the resolver) into the running framework
 * of the executor container: the container launches the base feature (platform, Feature Runtime,
 * this deployer), the executor's feature comes from a file and is installed, updated and removed
 * through the {@link FeatureRuntime}. A feature started with the framework cannot be updated; one
 * installed by the runtime can, and bundles both features share stay (the runtime prefers existing
 * bundles), so a flow whose bundles stay keeps running.
 * <p>
 * Without configuration the defaults of the container apply: /feature/executor.json, the variables
 * in /feature/variables.json, the catalog repository in /repository.
 */
@Component(configurationPid = FeatureDeployer.PID)
@Designate(ocd = FeatureDeployer.Config.class)
public class FeatureDeployer {

	public static final String PID = "org.eclipse.fennec.camel.flow.deployer";

	@ObjectClassDefinition(name = "Executor feature deployer", description = "Installs and updates the feature of the executor from a file through the Feature Runtime")
	public @interface Config {

		@AttributeDefinition(description = "The feature of the executor (JSON); updated when it changes, removed when it goes")
		String feature() default "/feature/executor.json";

		@AttributeDefinition(description = "The values of the feature's variables (JSON object, optional)")
		String variables() default "/feature/variables.json";

		@AttributeDefinition(description = "The repository of the release catalog (Maven layout)")
		String repository() default "/repository";

		@AttributeDefinition(description = "How often the files are compared, in milliseconds")
		long interval() default 2000;
	}

	private final ScheduledExecutorService scheduler;

	@Activate
	public FeatureDeployer(@Reference FeatureRuntime runtime, Config config) {
		Deployment deployment = new Deployment(runtime, Path.of(config.feature()), Path.of(config.variables()),
				Path.of(config.repository()));
		scheduler = Executors.newSingleThreadScheduledExecutor(r -> new Thread(r, "executor-feature-deployer"));
		scheduler.scheduleWithFixedDelay(deployment::check, 0, Math.max(100, config.interval()), TimeUnit.MILLISECONDS);
	}

	@Deactivate
	void deactivate() {
		scheduler.shutdownNow();
	}
}
