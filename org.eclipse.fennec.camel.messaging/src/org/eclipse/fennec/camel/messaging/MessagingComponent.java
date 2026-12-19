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

import java.util.Map;

import org.apache.camel.Endpoint;
import org.apache.camel.support.DefaultComponent;

/**
 * Camel component {@value #SCHEME}: {@code messaging:<channel>?target=<osgi.messaging.name>}
 * (see {@link MessagingEndpoint}).
 */
public class MessagingComponent extends DefaultComponent {

	public static final String SCHEME = "messaging";

	private final Messaging messaging;

	MessagingComponent(Messaging messaging) {
		this.messaging = messaging;
	}

	@Override
	protected Endpoint createEndpoint(String uri, String remaining, Map<String, Object> parameters) throws Exception {
		MessagingEndpoint endpoint = new MessagingEndpoint(uri, this, remaining, messaging);
		setProperties(endpoint, parameters);
		return endpoint;
	}
}
