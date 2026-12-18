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
package org.eclipse.fennec.camel.catalog.scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.fennec.camel.catalog.scanner.KarafFeatures.BundleRef;
import org.junit.jupiter.api.Test;

class KarafFeaturesTest {

	private static final String FEATURES = """
			<features xmlns="http://karaf.apache.org/xmlns/features/v1.6.0" name="test">
			  <feature name="spifly" version="1.0"><bundle>mvn:org.apache.aries.spifly/org.apache.aries.spifly.dynamic.bundle/1.3.7</bundle></feature>
			  <feature name="camel-core" version="4.18.4">
			    <config name="x">* = *</config>
			    <bundle>mvn:org.apache.camel.karaf/camel-api/4.18.4</bundle>
			    <bundle>mvn:org.apache.camel.karaf/camel-timer/4.18.4</bundle>
			  </feature>
			  <feature name="camel-kafka" version="4.18.4">
			    <feature>camel-core</feature>
			    <feature>spifly</feature>
			    <feature>missing</feature>
			    <bundle>wrap:mvn:org.apache.kafka/kafka-clients/3.9.2$overwrite=merge&amp;Bundle-Name=Wrap%20of%20Kafka&amp;SPI-Provider=*&amp;Import-Package=*;resolution:=optional</bundle>
			    <bundle>mvn:org.apache.camel.karaf/camel-kafka/4.18.4</bundle>
			    <bundle>mvn:org.apache.camel.karaf/camel-api/4.18.4</bundle>
			  </feature>
			</features>
			""";

	@Test
	void expandsClosureWithoutExcludedFeatures() throws Exception {
		KarafFeatures f = KarafFeatures.parse(new ByteArrayInputStream(FEATURES.getBytes(StandardCharsets.UTF_8)));
		Set<String> missing = new LinkedHashSet<>();
		List<BundleRef> bundles = f.expand(List.of("camel-kafka"), Set.of("spifly"), missing);
		assertEquals(List.of("org.apache.camel.karaf:camel-api:4.18.4", "org.apache.camel.karaf:camel-timer:4.18.4",
				"org.apache.kafka:kafka-clients:3.9.2", "org.apache.camel.karaf:camel-kafka:4.18.4"),
				bundles.stream().map(b -> b.coordinates().toString()).toList());
		assertEquals(Set.of("missing"), missing);
	}

	@Test
	void parsesWrapInstructions() {
		BundleRef ref = KarafFeatures.parseBundle(
				"wrap:mvn:org.apache.kafka/kafka-clients/3.9.2$overwrite=merge&Bundle-Name=Wrap%20of%20Kafka&SPI-Provider=*&Import-Package=*;resolution:=optional");
		assertTrue(ref.isWrap());
		assertEquals("Wrap of Kafka", ref.wrapInstructions().get("Bundle-Name"));
		assertEquals("*;resolution:=optional", ref.wrapInstructions().get("Import-Package"));
		Map<String, String> bnd = Wrapper.bndInstructions(ref.wrapInstructions());
		assertFalse(bnd.containsKey("overwrite"));
		assertFalse(bnd.containsKey("SPI-Provider"));
		assertEquals("org/apache/kafka/kafka-clients/3.9.2/kafka-clients-3.9.2-wrapped.jar",
				ref.coordinates().withClassifier("wrapped").repositoryPath());
	}

	@Test
	void parsesPlainBundle() {
		BundleRef ref = KarafFeatures.parseBundle("mvn:org.apache.camel.karaf/camel-kafka/4.18.4");
		assertFalse(ref.isWrap());
		assertNull(ref.coordinates().classifier());
		assertEquals("jar", ref.coordinates().type());
	}
}
