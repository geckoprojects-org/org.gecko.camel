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
package org.eclipse.fennec.camel.adapter.minio;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.ConnectException;

import org.apache.camel.CamelContext;
import org.apache.camel.ResolveEndpointFailedException;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of the minio adapter: runs on the resolved adapter.bndrun (Felix, nslm, no SPI Fly).
 */
@ExtendWith(BundleContextExtension.class)
class MinioAdapterTest {

	private CamelContext context;

	@BeforeEach
	void createContext(@InjectBundleContext BundleContext bundleContext) {
		context = new OsgiDefaultCamelContext(bundleContext);
	}

	@AfterEach
	void closeContext() throws Exception {
		context.close();
	}

	/**
	 * The minio endpoint checks its bucket when it is created. Without a server that ends in a
	 * ConnectException from OkHttp: proof that minio, OkHttp, okio and Kotlin are loaded and wired and
	 * actually sent an HTTP request.
	 */
	@Test
	void createsEndpointAndReachesForTheServer() throws Exception {
		context.start();
		ResolveEndpointFailedException e = assertThrows(ResolveEndpointFailedException.class, () -> context
				.getEndpoint("minio:adapter-test?accessKey=a&secretKey=b&endpoint=http://localhost:1"));
		Throwable root = e;
		while (root.getCause() != null) {
			root = root.getCause();
		}
		assertInstanceOf(ConnectException.class, root, () -> "unexpected cause " + e);
	}
}
