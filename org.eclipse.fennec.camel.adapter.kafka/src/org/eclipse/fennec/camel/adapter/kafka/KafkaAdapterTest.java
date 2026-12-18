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
package org.eclipse.fennec.camel.adapter.kafka;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import org.apache.camel.CamelContext;
import org.apache.camel.Endpoint;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.kafka.common.compress.Compression;
import org.apache.kafka.common.record.CompressionType;
import org.apache.kafka.common.record.RecordBatch;
import org.apache.kafka.common.utils.BufferSupplier;
import org.apache.kafka.common.utils.ByteBufferOutputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.junit5.context.BundleContextExtension;

/**
 * Release gate of the kafka adapter: runs on the resolved adapter.bndrun (Felix, nslm, no SPI Fly).
 */
@ExtendWith(BundleContextExtension.class)
class KafkaAdapterTest {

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
		Endpoint endpoint = context.getEndpoint("kafka:adapter-test?brokers=localhost:9092&compressionCodec=zstd");
		assertNotNull(endpoint);
		assertEquals("kafka", endpoint.getEndpointUri().substring(0, 5));
	}

	/**
	 * Compresses and decompresses with every codec of kafka-clients: proves that the compression
	 * libraries (and their native code for this platform) are in the runtime and wired, without a broker.
	 */
	@ParameterizedTest
	@EnumSource(value = CompressionType.class, names = { "GZIP", "SNAPPY", "LZ4", "ZSTD" })
	void compressionCodecsWork(CompressionType type) throws Exception {
		byte[] payload = "Kafka compression round trip through the adapter. ".repeat(100).getBytes(StandardCharsets.UTF_8);
		Compression compression = Compression.of(type).build();
		ByteBufferOutputStream buffer = new ByteBufferOutputStream(1024);
		try (OutputStream out = compression.wrapForOutput(buffer, RecordBatch.CURRENT_MAGIC_VALUE)) {
			out.write(payload);
		}
		ByteBuffer compressed = buffer.buffer().flip();
		assertTrue(compressed.remaining() < payload.length, type + " did not compress");
		try (InputStream in = compression.wrapForInput(compressed, RecordBatch.CURRENT_MAGIC_VALUE, BufferSupplier.create())) {
			assertArrayEquals(payload, in.readAllBytes());
		}
	}
}
