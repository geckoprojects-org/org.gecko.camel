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
package org.eclipse.fennec.camel.demo;

import org.apache.camel.CamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.osgi.service.component.annotations.Component;

/**
 * Makes the component demo known to Camel in OSGi: a ComponentResolver (component=demo) service.
 */
@Component(property = "component=" + DemoComponent.SCHEME)
public class DemoResolver implements ComponentResolver {

	@Override
	public DemoComponent resolveComponent(String name, CamelContext context) {
		return DemoComponent.SCHEME.equals(name) ? new DemoComponent() : null;
	}
}
