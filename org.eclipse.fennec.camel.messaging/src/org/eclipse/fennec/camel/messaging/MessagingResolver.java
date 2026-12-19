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
package org.eclipse.fennec.camel.messaging;

import org.apache.camel.CamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

/**
 * Makes the component messaging known to Camel in OSGi: a ComponentResolver (component=messaging)
 * service, the kind camel-core-osgi registers for component bundles. The messaging instances
 * (in memory, MQTT, AMQP ...) are configured in the runtime; an endpoint names one by
 * {@code target} (osgi.messaging.name).
 */
@Component(property = "component=" + MessagingComponent.SCHEME)
public class MessagingResolver implements ComponentResolver {

	private final OsgiMessaging messaging;

	@Activate
	public MessagingResolver(BundleContext context) {
		this.messaging = new OsgiMessaging(context);
	}

	@Deactivate
	void deactivate() {
		messaging.close();
	}

	@Override
	public MessagingComponent resolveComponent(String name, CamelContext context) {
		return MessagingComponent.SCHEME.equals(name) ? new MessagingComponent(messaging) : null;
	}
}
