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
package org.eclipse.fennec.camel.m2t;

import org.apache.camel.CamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.eclipse.fennec.m2x.m2t.api.M2tEngine;
import org.eclipse.fennec.m2x.m2t.api.annotation.require.RequireM2T;
import org.osgi.service.component.ComponentServiceObjects;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceScope;

/**
 * Makes the component m2t known to Camel in OSGi: a ComponentResolver (component=m2t) service, the
 * kind camel-core-osgi registers for component bundles. The annotation requires the engine bundle (resolve time: gates, catalog). Present only while an M2T engine is.
 */
@RequireM2T
@Component(property = "component=" + M2tComponent.SCHEME)
public class M2tResolver implements ComponentResolver {

	private final EngineSource<M2tEngine> engines;

	@Activate
	public M2tResolver(@Reference(scope = ReferenceScope.PROTOTYPE_REQUIRED) ComponentServiceObjects<M2tEngine> engines) {
		this.engines = EngineSource.of(engines);
	}

	@Override
	public M2tComponent resolveComponent(String name, CamelContext context) {
		return M2tComponent.SCHEME.equals(name) ? new M2tComponent(engines) : null;
	}
}
