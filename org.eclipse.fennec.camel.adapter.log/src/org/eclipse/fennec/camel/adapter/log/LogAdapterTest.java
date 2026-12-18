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
package org.eclipse.fennec.camel.adapter.log;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.slf4j.LoggerFactory;

/**
 * Release gate of the log adapter: runs on the resolved adapter.bndrun (Felix, nslm, no SPI Fly).
 */
@ExtendWith(BundleContextExtension.class)
class LogAdapterTest {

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
	void logsMessage() throws Exception {
		context.start();
		try (ProducerTemplate template = context.createProducerTemplate()) {
			template.sendBody("log:adapter-test?level=INFO", "hello from the log adapter");
		}
	}

	/**
	 * slf4j 2 finds its provider (slf4j.simple, another bundle) with java.util.ServiceLoader: mediated
	 * by nslm, without SPI Fly. Without a mediator slf4j falls back to the NOP logger.
	 */
	@Test
	void slf4jProviderFoundThroughNslm() {
		String factory = LoggerFactory.getILoggerFactory().getClass().getName();
		assertEquals("org.slf4j.simple.SimpleLoggerFactory", factory);
	}
}
