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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResource.CatalogRequirement;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResource.Kind;
import org.osgi.framework.namespace.HostNamespace;
import org.osgi.resource.Requirement;
import org.osgi.resource.Resource;
import org.osgi.resource.Wire;
import org.osgi.service.resolver.ResolutionException;
import org.osgi.service.resolver.Resolver;

/**
 * {@link CatalogResolver} on any {@link Resolver} (OSGi Resolver Service, Core 58): the Felix resolver
 * in plain Java ({@link FelixCatalogResolver}), the resolver service of the runtime in OSGi (e.g. the
 * portal's). Only the {@link CatalogResolveContext} over the catalog is ours.
 */
public class OsgiCatalogResolver implements CatalogResolver {

	private final Resolver resolver;

	public OsgiCatalogResolver(Resolver resolver) {
		this.resolver = Objects.requireNonNull(resolver, "resolver");
	}

	@Override
	public Resolution resolve(Request request) {
		CatalogResolveContext context = new CatalogResolveContext(request);
		Map<Resource, List<Wire>> wiring;
		try {
			wiring = resolver.resolve(context);
		} catch (ResolutionException e) {
			StringBuilder failure = new StringBuilder(String.valueOf(e.getMessage()));
			for (Requirement r : e.getUnresolvedRequirements()) {
				failure.append("\n  unresolved: ").append(r);
			}
			return new Resolution(request, List.of(), failure.toString());
		}

		Map<Resource, Reason> reasons = new LinkedHashMap<>();
		Map<Resource, List<String>> because = new LinkedHashMap<>();
		for (Resource r : wiring.keySet()) {
			if (context.isBase(r)) {
				reasons.put(r, Reason.PLATFORM);
			}
		}
		for (List<Wire> wires : wiring.values()) {
			for (Wire w : wires) {
				Resource provider = w.getProvider();
				Resource requirer = w.getRequirer();
				if (!(provider instanceof CatalogResource p) || p.kind() != Kind.ARTIFACT || context.isBase(provider)) {
					continue;
				}
				Reason reason = reason(w.getRequirement());
				reasons.merge(provider, reason, (a, b) -> a.compareTo(b) <= 0 ? a : b);
				because.computeIfAbsent(provider, k -> new ArrayList<>()).add(describe(requirer, w.getRequirement()));
			}
		}
		// fragments: only wired to their host, nobody wires to them
		for (Map.Entry<Resource, List<Wire>> e : wiring.entrySet()) {
			if (e.getKey() instanceof CatalogResource r && r.kind() == Kind.ARTIFACT && !reasons.containsKey(r)
					&& e.getValue().stream().anyMatch(w -> HostNamespace.HOST_NAMESPACE.equals(w.getRequirement().getNamespace()))) {
				reasons.put(r, Reason.FRAGMENT);
			}
		}

		List<Resolved> result = new ArrayList<>();
		for (Map.Entry<Resource, Reason> e : reasons.entrySet()) {
			Artifact artifact = ((CatalogResource) e.getKey()).artifact();
			result.add(new Resolved(artifact, e.getValue(), because.getOrDefault(e.getKey(), List.of())));
		}
		return new Resolution(request, result, null);
	}

	private static Reason reason(Requirement requirement) {
		if (requirement instanceof CatalogRequirement q) {
			return switch (q.origin()) {
			case FLOW -> Reason.FUNCTIONAL;
			case COMPANION -> Reason.COMPANION;
			case MANIFEST -> q.isOptional() ? Reason.OPTIONAL : Reason.REQUIREMENT;
			};
		}
		return Reason.REQUIREMENT;
	}

	private static String describe(Resource requirer, Requirement requirement) {
		String what = requirement instanceof CatalogRequirement q && q.usage() != null ? " (" + q.usage() + ")" : "";
		String filter = requirement.getDirectives().get("filter");
		return requirer + " -> " + requirement.getNamespace() + (filter == null ? "" : " " + filter) + what;
	}
}
