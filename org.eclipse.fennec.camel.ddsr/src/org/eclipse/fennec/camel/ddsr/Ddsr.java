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

import org.eclipse.fennec.services.client.DdsrServiceUnavailableException;
import org.eclipse.fennec.services.client.ServiceInvoker;
import org.eclipse.fennec.services.client.ServiceLocator;

/**
 * What the endpoints need from DDSR (OSGi: the DdsrClient and the InvokerProvider of the runtime;
 * plain Java: tests).
 */
interface Ddsr {

	/**
	 * An implementation of the service interface, with its descriptor.
	 *
	 * @param filter LDAP filter on the implementation, or null
	 * @throws DdsrServiceUnavailableException if there is none
	 */
	ServiceLocator locate(String interfaceName, String filter);

	/**
	 * The invoker for a flavor the implementation announces, in the order it announces them.
	 *
	 * @param streams the operation streams: only an invoker that carries streams will do
	 */
	ServiceInvoker invoker(ServiceLocator locator, boolean streams);
}
