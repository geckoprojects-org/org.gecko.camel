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

import java.util.ArrayList;
import java.util.List;

import org.eclipse.fennec.services.ServiceFlavor;
import org.eclipse.fennec.services.ServiceImplementation;
import org.eclipse.fennec.services.client.DdsrClient;
import org.eclipse.fennec.services.client.DdsrException;
import org.eclipse.fennec.services.client.DdsrServiceUnavailableException;
import org.eclipse.fennec.services.client.InvokerProvider;
import org.eclipse.fennec.services.client.ServiceInvoker;
import org.eclipse.fennec.services.client.ServiceLocator;

/**
 * DDSR through the client of the runtime: lookup with {@link DdsrClient#consumer()}, the invoker of
 * the first announced flavor this runtime speaks, as the client's own service proxies choose it.
 */
final class OsgiDdsr implements Ddsr {

	private final DdsrClient client;
	private final InvokerProvider invokers;

	OsgiDdsr(DdsrClient client, InvokerProvider invokers) {
		this.client = client;
		this.invokers = invokers;
	}

	@Override
	public ServiceLocator locate(String interfaceName, String filter) {
		return client.consumer().findFirst(interfaceName, filter)
				.orElseThrow(() -> new DdsrServiceUnavailableException(interfaceName, null, false));
	}

	@Override
	public ServiceInvoker invoker(ServiceLocator locator, boolean streams) {
		ServiceImplementation implementation = locator.implementation();
		List<String> announced = new ArrayList<>();
		if (implementation != null) {
			for (ServiceFlavor flavor : implementation.getFlavors()) {
				if (flavor.getKind() == null) {
					continue;
				}
				announced.add(flavor.getKind().getName());
				ServiceInvoker invoker = invokers.invokerFor(flavor.getKind());
				if (invoker != null && (!streams || invoker.carriesStreams())) {
					return invoker;
				}
			}
		}
		throw new DdsrException("the service is reachable over " + announced + " and this runtime speaks "
				+ invokers.flavors() + (streams ? " with streams" : "") + ": no transport in common");
	}
}
