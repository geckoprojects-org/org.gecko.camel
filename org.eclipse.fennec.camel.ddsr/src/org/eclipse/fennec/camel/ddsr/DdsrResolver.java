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

import org.apache.camel.CamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.eclipse.fennec.services.client.DdsrClient;
import org.eclipse.fennec.services.client.InvokerProvider;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Makes the component ddsr known to Camel in OSGi: a ComponentResolver (component=ddsr) service,
 * registered only while the runtime has a DDSR client and its invokers. The client is configured in
 * the runtime (PIDs org.eclipse.fennec.services.client and ...client.rest); a flow that uses ddsr
 * waits for it like for any other component.
 */
@Component(property = "component=" + DdsrComponent.SCHEME)
public class DdsrResolver implements ComponentResolver {

	private final Ddsr ddsr;

	@Activate
	public DdsrResolver(@Reference DdsrClient client, @Reference InvokerProvider invokers) {
		this.ddsr = new OsgiDdsr(client, invokers);
	}

	@Override
	public DdsrComponent resolveComponent(String name, CamelContext context) {
		return DdsrComponent.SCHEME.equals(name) ? new DdsrComponent(ddsr) : null;
	}
}
