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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Attribute;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.Directive;
import org.eclipse.fennec.camel.catalog.Namespaced;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;
import org.osgi.framework.Version;
import org.osgi.framework.namespace.IdentityNamespace;
import org.osgi.resource.Capability;
import org.osgi.resource.Namespace;
import org.osgi.resource.Requirement;
import org.osgi.resource.Resource;

/**
 * The catalog seen as {@link org.osgi.resource}: an artifact with the capabilities and requirements of
 * its manifest, plus the functional capabilities of its component twins and a mandatory identity
 * requirement per companion; the target platform as the system resource; a flow as a resource that
 * only requires.
 */
public final class CatalogResource implements Resource {

	/** What a resource stands for. */
	public enum Kind {
		ARTIFACT, SYSTEM, FLOW
	}

	private final Kind kind;
	private final String name;
	private final Artifact artifact;
	private final List<Capability> capabilities = new ArrayList<>();
	private final List<Requirement> requirements = new ArrayList<>();

	private CatalogResource(Kind kind, String name, Artifact artifact) {
		this.kind = kind;
		this.name = name;
		this.artifact = artifact;
	}

	/**
	 * An artifact of the catalog.
	 *
	 * @param twins the component twins of the artifact, whose functional capabilities it gets
	 */
	public static CatalogResource of(Artifact artifact, List<ComponentTwin> twins) {
		CatalogResource r = new CatalogResource(Kind.ARTIFACT, artifact.getBsn() + " " + artifact.getBundleVersion(),
				artifact);
		artifact.getCapabilities().forEach(c -> r.capabilities.add(r.capability(c)));
		twins.forEach(t -> r.capabilities.add(r.capability(t.getCapability())));
		artifact.getRequirements().forEach(q -> r.requirements.add(r.requirement(q, RequirementOrigin.MANIFEST, null)));
		for (Artifact companion : artifact.getCompanions()) {
			String filter = "(&(" + IdentityNamespace.IDENTITY_NAMESPACE + "=" + companion.getBsn() + ")("
					+ IdentityNamespace.CAPABILITY_VERSION_ATTRIBUTE + "=" + companion.getBundleVersion() + "))";
			r.requirements.add(new CatalogRequirement(r, IdentityNamespace.IDENTITY_NAMESPACE,
					Map.of(Namespace.REQUIREMENT_FILTER_DIRECTIVE, filter), Map.of(), RequirementOrigin.COMPANION, null));
		}
		return r;
	}

	/**
	 * The system resource of a target platform: framework, execution environment, native environment.
	 */
	public static CatalogResource system(TargetPlatform platform) {
		CatalogResource r = new CatalogResource(Kind.SYSTEM, "system:" + platform.getName(), null);
		platform.getSystemCapabilities().forEach(c -> r.capabilities.add(r.capability(c)));
		return r;
	}

	/**
	 * A flow: requires what its routes use.
	 */
	public static CatalogResource flow(String name, List<FunctionalRequirement> functional) {
		CatalogResource r = new CatalogResource(Kind.FLOW, "flow:" + name, null);
		for (FunctionalRequirement f : functional) {
			r.requirements.add(new CatalogRequirement(r, f.namespace(),
					Map.of(Namespace.REQUIREMENT_FILTER_DIRECTIVE, f.filter()), Map.of(), RequirementOrigin.FLOW,
					f.usage()));
		}
		return r;
	}

	public Kind kind() {
		return kind;
	}

	public String name() {
		return name;
	}

	/**
	 * The artifact, for {@link Kind#ARTIFACT}.
	 */
	public Artifact artifact() {
		return artifact;
	}

	@Override
	public List<Capability> getCapabilities(String namespace) {
		if (namespace == null) {
			return Collections.unmodifiableList(capabilities);
		}
		return capabilities.stream().filter(c -> c.getNamespace().equals(namespace)).toList();
	}

	@Override
	public List<Requirement> getRequirements(String namespace) {
		if (namespace == null) {
			return Collections.unmodifiableList(requirements);
		}
		return requirements.stream().filter(q -> q.getNamespace().equals(namespace)).toList();
	}

	@Override
	public String toString() {
		return name;
	}

	private Capability capability(Namespaced c) {
		return new CatalogCapability(this, c.getNamespace(), directives(c), attributes(c));
	}

	private Requirement requirement(Namespaced q, RequirementOrigin origin, String usage) {
		return new CatalogRequirement(this, q.getNamespace(), directives(q), attributes(q), origin, usage);
	}

	private static Map<String, String> directives(Namespaced n) {
		Map<String, String> result = new LinkedHashMap<>();
		for (Directive d : n.getDirectives()) {
			result.put(d.getName(), d.getValue());
		}
		return Collections.unmodifiableMap(result);
	}

	private static Map<String, Object> attributes(Namespaced n) {
		Map<String, Object> result = new LinkedHashMap<>();
		for (Attribute a : n.getAttributes()) {
			result.put(a.getName(), value(a));
		}
		return Collections.unmodifiableMap(result);
	}

	/**
	 * The typed value of an attribute, as the framework sees it.
	 */
	static Object value(Attribute a) {
		return switch (a.getType()) {
		case VERSION -> Version.parseVersion(a.getValue());
		case LONG -> Long.valueOf(a.getValue());
		case DOUBLE -> Double.valueOf(a.getValue());
		case LIST_STRING -> List.copyOf(a.getValues());
		case LIST_VERSION -> a.getValues().stream().map(Version::parseVersion).toList();
		case LIST_LONG -> a.getValues().stream().map(Long::valueOf).toList();
		case LIST_DOUBLE -> a.getValues().stream().map(Double::valueOf).toList();
		default -> a.getValue();
		};
	}

	/** Where a requirement comes from. */
	public enum RequirementOrigin {
		/** the manifest of the artifact */
		MANIFEST,
		/** a companion of the component bundle (its adapter) */
		COMPANION,
		/** the flow */
		FLOW
	}

	/**
	 * A capability of a catalog resource.
	 */
	public static final class CatalogCapability implements Capability {

		private final Resource resource;
		private final String namespace;
		private final Map<String, String> directives;
		private final Map<String, Object> attributes;

		CatalogCapability(Resource resource, String namespace, Map<String, String> directives,
				Map<String, Object> attributes) {
			this.resource = resource;
			this.namespace = namespace;
			this.directives = directives;
			this.attributes = attributes;
		}

		@Override
		public String getNamespace() {
			return namespace;
		}

		@Override
		public Map<String, String> getDirectives() {
			return directives;
		}

		@Override
		public Map<String, Object> getAttributes() {
			return attributes;
		}

		@Override
		public Resource getResource() {
			return resource;
		}

		@Override
		public String toString() {
			return namespace + attributes + " of " + resource;
		}
	}

	/**
	 * A requirement of a catalog resource, with its origin.
	 */
	public static final class CatalogRequirement implements Requirement {

		private final Resource resource;
		private final String namespace;
		private final Map<String, String> directives;
		private final Map<String, Object> attributes;
		private final RequirementOrigin origin;
		private final String usage;

		CatalogRequirement(Resource resource, String namespace, Map<String, String> directives,
				Map<String, Object> attributes, RequirementOrigin origin, String usage) {
			this.resource = resource;
			this.namespace = namespace;
			this.directives = directives;
			this.attributes = attributes;
			this.origin = origin;
			this.usage = usage;
		}

		@Override
		public String getNamespace() {
			return namespace;
		}

		@Override
		public Map<String, String> getDirectives() {
			return directives;
		}

		@Override
		public Map<String, Object> getAttributes() {
			return attributes;
		}

		@Override
		public Resource getResource() {
			return resource;
		}

		public RequirementOrigin origin() {
			return origin;
		}

		/**
		 * For a flow requirement: where the flow uses it.
		 */
		public String usage() {
			return usage;
		}

		public boolean isOptional() {
			return Namespace.RESOLUTION_OPTIONAL.equals(directives.get(Namespace.REQUIREMENT_RESOLUTION_DIRECTIVE));
		}

		public String filter() {
			return directives.get(Namespace.REQUIREMENT_FILTER_DIRECTIVE);
		}

		@Override
		public String toString() {
			return namespace + (filter() == null ? "" : filter()) + (isOptional() ? " (optional)" : "") + " of "
					+ resource;
		}
	}
}
