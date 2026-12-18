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
package org.eclipse.fennec.camel.adapter.ftp;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.camel.CamelContext;
import org.apache.camel.Endpoint;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of the ftp adapter: runs on the resolved adapter.bndrun (Felix, nslm, no SPI Fly).
 */
@ExtendWith(BundleContextExtension.class)
class FtpAdapterTest {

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
	void createsEndpoints() throws Exception {
		context.start();
		for (String uri : new String[] { "ftp://localhost:2121/in", "ftps://localhost:2121/in", "sftp://localhost:2222/in" }) {
			Endpoint endpoint = context.getEndpoint(uri);
			assertNotNull(endpoint, uri);
		}
	}
}
