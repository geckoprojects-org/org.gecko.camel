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
package org.eclipse.fennec.camel.adapter.jackson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.support.DefaultExchange;
import org.apache.camel.support.service.ServiceHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of the jackson adapter: runs on the resolved adapter.bndrun (Felix, nslm, no SPI Fly).
 */
@ExtendWith(BundleContextExtension.class)
class JacksonAdapterTest {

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
	void marshalsJson() throws Exception {
		context.start();
		DataFormat jackson = context.resolveDataFormat("jackson");
		assertNotNull(jackson);
		ServiceHelper.startService(jackson);
		Exchange exchange = new DefaultExchange(context);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		jackson.marshal(exchange, Map.of("adapter", "jackson"), out);
		assertEquals("{\"adapter\":\"jackson\"}", out.toString(StandardCharsets.UTF_8));
	}
}
