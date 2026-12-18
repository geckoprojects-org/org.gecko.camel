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
package org.eclipse.fennec.camel.ocl;

import org.apache.camel.CamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.apache.camel.spi.Language;
import org.apache.camel.spi.LanguageResolver;
import org.eclipse.fennec.m2x.ocl.api.OclEngine;
import org.eclipse.fennec.m2x.ocl.api.annotation.require.RequireOCL;
import org.osgi.service.component.ComponentServiceObjects;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceScope;

/**
 * Makes the language and the component ocl known to Camel in OSGi: a LanguageResolver
 * (language=ocl) and ComponentResolver (component=ocl) service, the kind camel-core-osgi registers
 * for component bundles. The annotation requires the engine bundle (resolve time: gates, catalog). Present only while an OCL engine is.
 */
@RequireOCL
@Component(property = { "component=" + OclComponent.SCHEME,
		"language=" + OclLanguage.NAME })
public class OclResolver implements ComponentResolver, LanguageResolver {

	private final EngineSource<OclEngine> engines;

	@Activate
	public OclResolver(@Reference(scope = ReferenceScope.PROTOTYPE_REQUIRED) ComponentServiceObjects<OclEngine> engines) {
		this.engines = EngineSource.of(engines);
	}

	@Override
	public OclComponent resolveComponent(String name, CamelContext context) {
		return OclComponent.SCHEME.equals(name) ? new OclComponent(engines) : null;
	}

	@Override
	public Language resolveLanguage(String name, CamelContext context) {
		return OclLanguage.NAME.equals(name) ? new OclLanguage(engines) : null;
	}
}
