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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;

/**
 * Resolves the functional requirements of a flow against a catalog for one target platform. A small
 * interface, so that the resolver behind it (Felix, eclipse-resolver) can be exchanged.
 */
public interface CatalogResolver {

	/**
	 * What to resolve.
	 *
	 * @param catalog the catalog
	 * @param platform the target platform; its base feature is always part of the result
	 * @param name id of the flow, for the feature
	 * @param version version of the flow, for the feature
	 * @param requirements the functional requirements of the flow
	 * @param resolveOptional resolve optional requirements when the catalog has a provider (the rule);
	 *            false: leave them to the platform, as bnd does
	 * @param artifacts the artifacts of the catalog that may be used (e.g. only one adapter)
	 * @param runtimeModels the models are provided by the runtime (e.g. dynamic EPackages from the Model
	 *            Atlas): the model requirements of the flow are not resolved against the catalog, they
	 *            are {@link #external()}
	 */
	record Request(Catalog catalog, TargetPlatform platform, String name, String version,
			List<FunctionalRequirement> requirements, boolean resolveOptional, Predicate<Artifact> artifacts,
			boolean runtimeModels) {

		public Request(Catalog catalog, TargetPlatform platform, String name, String version,
				List<FunctionalRequirement> requirements) {
			this(catalog, platform, name, version, requirements, true, a -> true, false);
		}

		public Request(Catalog catalog, TargetPlatform platform, String name, String version,
				List<FunctionalRequirement> requirements, boolean resolveOptional, Predicate<Artifact> artifacts) {
			this(catalog, platform, name, version, requirements, resolveOptional, artifacts, false);
		}

		/**
		 * The request for a flow: its id, version and functional requirements.
		 */
		public static Request of(Catalog catalog, TargetPlatform platform, Flow flow) {
			return new Request(catalog, platform, flow.getId(), flow.getVersion(), FunctionalRequirement.of(flow));
		}

		/**
		 * The request for several flows that run together (one executor, one feature): one resolve over
		 * the union of their functional requirements. Every requirement keeps its flow ("flow id, route
		 * ..."), so the reasons of the result name the flow that pulled an artifact in.
		 *
		 * @param name id of the feature (e.g. the executor id)
		 * @param version version of the feature
		 * @param flows the flows, each with a distinct id
		 */
		public static Request of(Catalog catalog, TargetPlatform platform, String name, String version,
				Collection<Flow> flows) {
			List<FunctionalRequirement> union = new ArrayList<>();
			Set<String> ids = new HashSet<>();
			for (Flow flow : flows) {
				if (!ids.add(flow.getId())) {
					throw new IllegalArgumentException("Two flows with the id " + flow.getId());
				}
				for (FunctionalRequirement f : FunctionalRequirement.of(flow)) {
					union.add(new FunctionalRequirement(f.namespace(), f.name(), "flow " + flow.getId() + ", " + f.usage()));
				}
			}
			return new Request(catalog, platform, name, version, union);
		}

		public Request withoutOptional() {
			return new Request(catalog, platform, name, version, requirements, false, artifacts, runtimeModels);
		}

		public Request restrictedTo(Predicate<Artifact> allowed) {
			return new Request(catalog, platform, name, version, requirements, resolveOptional, allowed, runtimeModels);
		}

		/**
		 * The same request, with the models provided by the runtime: no model bundle from the catalog,
		 * the executor waits for the models (a ResourceSetFactory with their nsURI) at runtime.
		 */
		public Request withRuntimeModels() {
			return new Request(catalog, platform, name, version, requirements, resolveOptional, artifacts, true);
		}

		/**
		 * The requirements resolved against the catalog: all, or all but the models when they are
		 * provided by the runtime.
		 */
		public List<FunctionalRequirement> resolvable() {
			return requirements.stream().filter(r -> !isExternal(r)).toList();
		}

		/**
		 * The requirements left to the runtime (reason EXTERNAL in the report): the models, when
		 * {@link #runtimeModels()}; otherwise none.
		 */
		public List<FunctionalRequirement> external() {
			return requirements.stream().filter(this::isExternal).toList();
		}

		private boolean isExternal(FunctionalRequirement r) {
			return runtimeModels && FunctionalRequirement.MODEL.equals(r.namespace());
		}
	}

	/** Why an artifact is in the result. */
	enum Reason {
		/** the base feature of the target platform */
		PLATFORM,
		/** provides a component, language or data format the flow uses */
		FUNCTIONAL,
		/** a mandatory requirement of another artifact */
		REQUIREMENT,
		/** a companion of a component bundle (from its adapter) */
		COMPANION,
		/** only optional requirements of other artifacts */
		OPTIONAL,
		/** a fragment attached to a host of the result */
		FRAGMENT
	}

	/**
	 * An artifact of the result.
	 *
	 * @param artifact the artifact
	 * @param reason the strongest reason it is there
	 * @param because the requirements that pulled it in, readable
	 */
	record Resolved(Artifact artifact, Reason reason, List<String> because) {
	}

	/**
	 * The result.
	 *
	 * @param request the request
	 * @param artifacts the artifacts to install, platform base included, or empty on failure
	 * @param failure the resolver's explanation, or null
	 */
	record Resolution(Request request, List<Resolved> artifacts, String failure) {

		public boolean isResolved() {
			return failure == null;
		}

		/**
		 * The requirements of the flow that the runtime provides, not an artifact of the result.
		 */
		public List<FunctionalRequirement> external() {
			return request.external();
		}
	}

	Resolution resolve(Request request);
}
