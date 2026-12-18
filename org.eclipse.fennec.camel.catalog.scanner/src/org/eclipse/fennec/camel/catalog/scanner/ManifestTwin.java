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

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Attribute;
import org.eclipse.fennec.camel.catalog.AttributeType;
import org.eclipse.fennec.camel.catalog.Capability;
import org.eclipse.fennec.camel.catalog.CatalogFactory;
import org.eclipse.fennec.camel.catalog.Directive;
import org.eclipse.fennec.camel.catalog.Namespaced;
import org.eclipse.fennec.camel.catalog.Requirement;
import org.osgi.framework.Version;
import org.osgi.framework.namespace.IdentityNamespace;
import org.osgi.resource.Resource;

import aQute.bnd.osgi.resource.ResourceBuilder;

/**
 * Maps the manifest of a jar onto the capabilities and requirements of an {@link Artifact}, 1:1 as
 * the framework will see them. bnd's {@link ResourceBuilder} does the parsing.
 */
public class ManifestTwin {

	/**
	 * Namespaces bnd adds that do not come from the manifest. bnd.multirelease links a multi-release
	 * jar to synthetic resources per Java release; the twin keeps the main manifest, which is what the
	 * framework reads.
	 */
	private static final Set<String> NOT_FROM_MANIFEST = Set.of("osgi.content", "bnd.hashes", "bnd.multirelease");

	private final CatalogFactory factory = CatalogFactory.eINSTANCE;

	/**
	 * Parses the jar and fills capabilities, requirements, BSN and bundle version of the artifact.
	 *
	 * @return false if the jar is no bundle (no osgi.identity)
	 */
	public boolean fill(Artifact artifact, Path jar) {
		return fill(artifact, ResourceBuilder.parse(jar.toFile(), jar.toUri()));
	}

	/**
	 * Fills capabilities, requirements, BSN and bundle version of the artifact from a resource.
	 *
	 * @return false if the resource is no bundle (no osgi.identity)
	 */
	public boolean fill(Artifact artifact, Resource resource) {
		boolean bundle = false;
		for (var c : resource.getCapabilities(null)) {
			if (NOT_FROM_MANIFEST.contains(c.getNamespace())) {
				continue;
			}
			if (IdentityNamespace.IDENTITY_NAMESPACE.equals(c.getNamespace())) {
				bundle = true;
				artifact.setBsn(String.valueOf(c.getAttributes().get(IdentityNamespace.IDENTITY_NAMESPACE)));
				Object v = c.getAttributes().get(IdentityNamespace.CAPABILITY_VERSION_ATTRIBUTE);
				artifact.setBundleVersion(v == null ? "0.0.0" : v.toString());
			}
			Capability cap = factory.createCapability();
			copy(c.getNamespace(), c.getAttributes(), c.getDirectives(), cap);
			artifact.getCapabilities().add(cap);
		}
		for (var r : resource.getRequirements(null)) {
			if (NOT_FROM_MANIFEST.contains(r.getNamespace())) {
				continue;
			}
			Requirement req = factory.createRequirement();
			copy(r.getNamespace(), r.getAttributes(), r.getDirectives(), req);
			artifact.getRequirements().add(req);
		}
		return bundle;
	}

	/**
	 * Copies the capabilities of a resource, e.g. into the system capabilities of a target platform.
	 */
	public void copyCapabilities(Resource resource, List<Capability> target) {
		for (var c : resource.getCapabilities(null)) {
			if (NOT_FROM_MANIFEST.contains(c.getNamespace())) {
				continue;
			}
			Capability cap = factory.createCapability();
			copy(c.getNamespace(), c.getAttributes(), c.getDirectives(), cap);
			target.add(cap);
		}
	}

	private void copy(String namespace, Map<String, Object> attributes, Map<String, String> directives,
			Namespaced target) {
		target.setNamespace(namespace);
		attributes.forEach((k, v) -> target.getAttributes().add(attribute(k, v)));
		directives.forEach((k, v) -> {
			Directive d = factory.createDirective();
			d.setName(k);
			d.setValue(v);
			target.getDirectives().add(d);
		});
	}

	/**
	 * A typed attribute, keeping the type the manifest declared.
	 */
	public Attribute attribute(String name, Object value) {
		Attribute a = factory.createAttribute();
		a.setName(name);
		if (value instanceof List<?> list) {
			Object first = list.isEmpty() ? "" : list.get(0);
			a.setType(switch (scalarType(first)) {
				case VERSION -> AttributeType.LIST_VERSION;
				case LONG -> AttributeType.LIST_LONG;
				case DOUBLE -> AttributeType.LIST_DOUBLE;
				default -> AttributeType.LIST_STRING;
			});
			list.forEach(e -> a.getValues().add(String.valueOf(e)));
		} else {
			a.setType(scalarType(value));
			a.setValue(String.valueOf(value));
		}
		return a;
	}

	private static AttributeType scalarType(Object value) {
		if (value instanceof Version) {
			return AttributeType.VERSION;
		}
		if (value instanceof Long || value instanceof Integer) {
			return AttributeType.LONG;
		}
		if (value instanceof Double || value instanceof Float) {
			return AttributeType.DOUBLE;
		}
		return AttributeType.STRING;
	}
}
