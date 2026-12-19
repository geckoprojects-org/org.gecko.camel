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
package org.eclipse.fennec.camel.catalog.resolver;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.osgi.framework.Version;
import org.osgi.resource.Capability;
import org.osgi.resource.Requirement;
import org.osgi.resource.Resource;

/**
 * The matching rules that came from bndlib's ResourceUtils before.
 */
class CapabilityMatcherTest {

	private final CapabilityMatcher matcher = new CapabilityMatcher();

	record Cap(String namespace, Map<String, String> directives, Map<String, Object> attributes) implements Capability {
		public String getNamespace() { return namespace; }
		public Map<String, String> getDirectives() { return directives; }
		public Map<String, Object> getAttributes() { return attributes; }
		public Resource getResource() { return null; }
	}

	record Req(String namespace, Map<String, String> directives) implements Requirement {
		public String getNamespace() { return namespace; }
		public Map<String, String> getDirectives() { return directives; }
		public Map<String, Object> getAttributes() { return Map.of(); }
		public Resource getResource() { return null; }
	}

	private static Req filter(String namespace, String filter) {
		return new Req(namespace, Map.of("filter", filter));
	}

	@Test
	void versionRangesCompareAsVersions() {
		Cap pkg = new Cap("osgi.wiring.package", Map.of(),
				Map.of("osgi.wiring.package", "org.apache.camel", "version", new Version(4, 18, 4)));
		assertTrue(matcher.matches(filter("osgi.wiring.package",
				"(&(osgi.wiring.package=org.apache.camel)(version>=4.10.0)(!(version>=5.0.0)))"), pkg));
		assertFalse(matcher.matches(filter("osgi.wiring.package",
				"(&(osgi.wiring.package=org.apache.camel)(version>=4.19.0))"), pkg));
	}

	@Test
	void listAttributesMatchAnyElement() {
		Cap ee = new Cap("osgi.ee", Map.of(),
				Map.of("osgi.ee", "JavaSE", "version", List.of(new Version(17, 0, 0), new Version(21, 0, 0))));
		assertTrue(matcher.matches(filter("osgi.ee", "(&(osgi.ee=JavaSE)(version=21))"), ee));
		assertFalse(matcher.matches(filter("osgi.ee", "(&(osgi.ee=JavaSE)(version=25))"), ee));
	}

	@Test
	void otherNamespaceNeverMatches() {
		Cap c = new Cap("camel.component", Map.of(), Map.of("scheme", "kafka"));
		assertFalse(matcher.matches(filter("camel.language", "(scheme=kafka)"), c));
		assertTrue(matcher.matches(new Req("camel.component", Map.of()), c));
	}

	@Test
	void mandatoryAttributesMustBeNamedInWiringNamespaces() {
		Cap pkg = new Cap("osgi.wiring.package", Map.of("mandatory", "vendor"),
				Map.of("osgi.wiring.package", "p", "vendor", "dim"));
		assertFalse(matcher.matches(filter("osgi.wiring.package", "(osgi.wiring.package=p)"), pkg));
		assertTrue(matcher.matches(filter("osgi.wiring.package", "(&(osgi.wiring.package=p)(vendor=dim))"), pkg));
		assertFalse(matcher.matches(new Req("osgi.wiring.package", Map.of()), pkg));
		Cap other = new Cap("camel.component", Map.of("mandatory", "vendor"), Map.of("scheme", "x"));
		assertTrue(matcher.matches(filter("camel.component", "(scheme=x)"), other));
	}

	@Test
	void activeCapabilitiesServeOnlyActiveRequirements() {
		Cap active = new Cap("osgi.extender", Map.of("effective", "active"), Map.of("osgi.extender", "x"));
		assertFalse(matcher.matches(filter("osgi.extender", "(osgi.extender=x)"), active));
		assertTrue(matcher.matches(new Req("osgi.extender", Map.of("filter", "(osgi.extender=x)", "effective", "active")),
				active));
	}

	@Test
	void anInvalidFilterIsNamed() {
		Cap c = new Cap("camel.component", Map.of(), Map.of("scheme", "kafka"));
		assertThrows(IllegalArgumentException.class, () -> matcher.matches(filter("camel.component", "(scheme=kafka"), c));
	}
}
