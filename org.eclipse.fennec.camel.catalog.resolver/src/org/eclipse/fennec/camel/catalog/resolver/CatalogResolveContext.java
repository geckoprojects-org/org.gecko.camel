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
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.ArtifactOrigin;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Request;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResource.CatalogRequirement;
import org.osgi.framework.Version;
import org.osgi.framework.namespace.PackageNamespace;
import org.osgi.resource.Capability;
import org.osgi.resource.Namespace;
import org.osgi.resource.Requirement;
import org.osgi.resource.Resource;
import org.osgi.resource.Wiring;
import org.osgi.service.resolver.HostedCapability;
import org.osgi.service.resolver.ResolveContext;
/**
 * The resolve context over a catalog and one target platform. Mandatory are the system resource, the
 * base feature and the flow. Candidates come from the system resource first, then the base, then the
 * other artifacts, highest version first.
 * <p>
 * The rule for optional requirements: resolved when the catalog has a provider, left open without
 * error otherwise (e.g. com.ibm.security.krb5, which only IBM JDKs have). With
 * {@link Request#resolveOptional()} false, an optional requirement is satisfied only by the system
 * resource or the base, as bnd does.
 */
public class CatalogResolveContext extends ResolveContext {

	private final CatalogResource system;
	private final CatalogResource flow;
	private final List<CatalogResource> base = new ArrayList<>();
	private final List<CatalogResource> artifacts = new ArrayList<>();
	private final Map<Artifact, CatalogResource> byArtifact = new HashMap<>();
	private final Map<String, List<Capability>> capabilities = new HashMap<>();
	private final boolean resolveOptional;
	private final CapabilityMatcher matcher = new CapabilityMatcher();

	public CatalogResolveContext(Request request) {
		this.resolveOptional = request.resolveOptional();
		Map<Artifact, List<ComponentTwin>> twins = new HashMap<>();
		for (ComponentTwin t : request.catalog().getComponents()) {
			twins.computeIfAbsent(t.getArtifact(), a -> new ArrayList<>()).add(t);
		}
		system = CatalogResource.system(request.platform());
		Set<Artifact> baseArtifacts = new LinkedHashSet<>(request.platform().getBaseFeature());
		for (Artifact a : request.catalog().getArtifacts()) {
			boolean inBase = baseArtifacts.contains(a);
			if (a.getBsn() == null || (!inBase && a.getOrigin() == ArtifactOrigin.PLATFORM)
					|| (!inBase && !request.artifacts().test(a))) {
				continue; // no bundle, the framework (its capabilities are the system resource's) or excluded
			}
			CatalogResource r = CatalogResource.of(a, twins.getOrDefault(a, List.of()));
			byArtifact.put(a, r);
			(inBase ? base : artifacts).add(r);
		}
		flow = CatalogResource.flow(request.name(), request.requirements());

		index(system);
		base.forEach(this::index);
		artifacts.forEach(this::index);
		Comparator<Capability> order = Comparator.comparingInt(this::rank)
				.thenComparing(CatalogResolveContext::version, Comparator.reverseOrder());
		capabilities.values().forEach(list -> list.sort(order));
	}

	private void index(CatalogResource r) {
		for (Capability c : r.getCapabilities(null)) {
			capabilities.computeIfAbsent(c.getNamespace(), n -> new ArrayList<>()).add(c);
		}
	}

	private int rank(Capability c) {
		Resource r = c.getResource();
		if (r == system) {
			return 0;
		}
		return base.contains(r) ? 1 : 2;
	}

	private static Version version(Capability c) {
		Object v = c.getAttributes().get(PackageNamespace.CAPABILITY_VERSION_ATTRIBUTE);
		if (v == null) {
			v = c.getAttributes().get(PackageNamespace.CAPABILITY_BUNDLE_VERSION_ATTRIBUTE);
		}
		return v instanceof Version version ? version : Version.emptyVersion;
	}

	public CatalogResource system() {
		return system;
	}

	public CatalogResource flow() {
		return flow;
	}

	public boolean isBase(Resource r) {
		return base.contains(r);
	}

	public CatalogResource resource(Artifact a) {
		return byArtifact.get(a);
	}

	@Override
	public Collection<Resource> getMandatoryResources() {
		List<Resource> result = new ArrayList<>();
		result.add(system);
		result.addAll(base);
		result.add(flow);
		return result;
	}

	@Override
	public List<Capability> findProviders(Requirement requirement) {
		List<Capability> candidates = capabilities.getOrDefault(requirement.getNamespace(), List.of());
		boolean optional = requirement instanceof CatalogRequirement q && q.isOptional();
		List<Capability> result = new ArrayList<>();
		for (Capability c : candidates) {
			if (optional && !resolveOptional && rank(c) > 1 && c.getResource() != requirement.getResource()) {
				continue;
			}
			if (matcher.matches(requirement, c)) {
				result.add(c);
			}
		}
		return result;
	}

	@Override
	public int insertHostedCapability(List<Capability> capabilities, HostedCapability hostedCapability) {
		capabilities.add(hostedCapability);
		return capabilities.size() - 1;
	}

	@Override
	public boolean isEffective(Requirement requirement) {
		String effective = requirement.getDirectives().get(Namespace.REQUIREMENT_EFFECTIVE_DIRECTIVE);
		return effective == null || Namespace.EFFECTIVE_RESOLVE.equals(effective);
	}

	@Override
	public Map<Resource, Wiring> getWirings() {
		return Map.of();
	}
}
