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
package org.eclipse.fennec.camel.adapter.pahomqtt5;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.camel.CamelContext;
import org.apache.camel.Endpoint;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.eclipse.paho.mqttv5.client.internal.NetworkModuleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of the paho-mqtt5 adapter: runs on the resolved adapter.bndrun (Felix, nslm, no SPI Fly).
 */
@ExtendWith(BundleContextExtension.class)
class PahoMqtt5AdapterTest {

	private CamelContext context;

	@BeforeEach
	void createContext(@InjectBundleContext BundleContext bundleContext) {
		context = new OsgiDefaultCamelContext(bundleContext);
	}

	@AfterEach
	void closeContext() throws Exception {
		context.close();
	}

	@Test
	void createsEndpoint() throws Exception {
		context.start();
		Endpoint endpoint = context.getEndpoint("paho-mqtt5:adapter/test?brokerUrl=tcp://localhost:1883");
		assertNotNull(endpoint);
	}

	/**
	 * The paho client finds its network modules (tcp, ssl, ws, wss) with java.util.ServiceLoader in its
	 * own bundle class loader: works without a mediator.
	 */
	@Test
	void networkModulesFoundByServiceLoader() {
		NetworkModuleService.validateURI("tcp://localhost:1883");
		NetworkModuleService.validateURI("ssl://localhost:8883");
		NetworkModuleService.validateURI("ws://localhost:8080/mqtt");
	}
}
