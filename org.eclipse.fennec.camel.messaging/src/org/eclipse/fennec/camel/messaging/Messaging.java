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

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.function.Consumer;

import org.gecko.messaging.api.Message;

/**
 * The messaging instances the endpoints use (OSGi: the services of OSGi Messaging; plain Java: tests).
 * An instance is selected by its name ({@code osgi.messaging.name}); null means any.
 */
interface Messaging {

	/**
	 * Publishes and waits until the instance took the message.
	 *
	 * @throws IllegalStateException if there is no such instance
	 */
	void publish(String target, String channel, ByteBuffer payload, String contentType, Map<String, Object> headers)
			throws Exception;

	/**
	 * Hands every message of the channel to the handler, as long as the instance is there: the
	 * subscription follows the instance (ends when it goes, starts again when it is back). Closing ends
	 * it for good.
	 */
	AutoCloseable subscribe(String target, String channel, Consumer<Message> handler);
}
