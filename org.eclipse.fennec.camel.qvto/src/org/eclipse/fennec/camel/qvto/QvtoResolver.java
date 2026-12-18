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
package org.eclipse.fennec.camel.qvto;

import org.apache.camel.CamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.eclipse.fennec.m2x.qvto.api.QvtoEngine;
import org.eclipse.fennec.m2x.qvto.api.annotation.require.RequireQVTO;
import org.osgi.service.component.ComponentServiceObjects;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceScope;

/**
 * Makes the component qvto known to Camel in OSGi: a ComponentResolver (component=qvto) service, the
 * kind camel-core-osgi registers for component bundles. The annotation requires the engine bundle (resolve time: gates, catalog). Present only while a QVT-O engine is.
 */
@RequireQVTO
@Component(property = "component=" + QvtoComponent.SCHEME)
public class QvtoResolver implements ComponentResolver {

	private final EngineSource<QvtoEngine> engines;

	@Activate
	public QvtoResolver(@Reference(scope = ReferenceScope.PROTOTYPE_REQUIRED) ComponentServiceObjects<QvtoEngine> engines) {
		this.engines = EngineSource.of(engines);
	}

	@Override
	public QvtoComponent resolveComponent(String name, CamelContext context) {
		return QvtoComponent.SCHEME.equals(name) ? new QvtoComponent(engines) : null;
	}
}
