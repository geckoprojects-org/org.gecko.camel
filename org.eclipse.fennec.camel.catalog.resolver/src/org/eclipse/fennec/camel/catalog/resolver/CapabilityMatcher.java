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

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.osgi.framework.Filter;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.namespace.AbstractWiringNamespace;
import org.osgi.resource.Capability;
import org.osgi.resource.Namespace;
import org.osgi.resource.Requirement;

/**
 * Does a capability satisfy a requirement (Core 3.3.6, 3.7.8)? Same namespace, the capability is
 * effective for the requirement, the filter matches its attributes, and for the osgi.wiring.*
 * namespaces the filter names every mandatory attribute.
 * <p>
 * The filter is the framework API's ({@link FrameworkUtil#createFilter(String)}), which works without
 * a running framework. Filters are parsed once.
 */
final class CapabilityMatcher {

	/** Attribute names in a filter string, for the mandatory directive. */
	private static final Pattern ATTRIBUTE = Pattern.compile("\\(\\s*([^()=<>~\\s]+)\\s*[=<>~][^)]+\\)");

	private final Map<String, Filter> filters = new ConcurrentHashMap<>();

	boolean matches(Requirement requirement, Capability capability) {
		if (!requirement.getNamespace().equals(capability.getNamespace()) || !isEffective(requirement, capability)) {
			return false;
		}
		String filter = requirement.getDirectives().get(Namespace.REQUIREMENT_FILTER_DIRECTIVE);
		if (filter != null && !filter(filter).matches(capability.getAttributes())) {
			return false;
		}
		return !capability.getNamespace().startsWith("osgi.wiring.") || namesMandatory(filter, capability);
	}

	private Filter filter(String filter) {
		return filters.computeIfAbsent(filter, f -> {
			try {
				return FrameworkUtil.createFilter(f);
			} catch (InvalidSyntaxException e) {
				throw new IllegalArgumentException("Invalid requirement filter " + f, e);
			}
		});
	}

	/** A capability effective "resolve" (the default) serves every requirement, otherwise only an equal one. */
	private static boolean isEffective(Requirement requirement, Capability capability) {
		String effective = capability.getDirectives().get(Namespace.CAPABILITY_EFFECTIVE_DIRECTIVE);
		if (effective == null || Namespace.EFFECTIVE_RESOLVE.equals(effective)) {
			return true;
		}
		String wanted = requirement.getDirectives().get(Namespace.REQUIREMENT_EFFECTIVE_DIRECTIVE);
		return effective.equals(wanted == null ? Namespace.EFFECTIVE_RESOLVE : wanted);
	}

	private static boolean namesMandatory(String filter, Capability capability) {
		String mandatory = capability.getDirectives().get(AbstractWiringNamespace.CAPABILITY_MANDATORY_DIRECTIVE);
		if (mandatory == null) {
			return true;
		}
		if (filter == null) {
			return false;
		}
		Set<String> missing = new HashSet<>();
		Arrays.stream(mandatory.split(",")).map(String::trim).filter(s -> !s.isEmpty()).forEach(missing::add);
		for (Matcher m = ATTRIBUTE.matcher(filter); m.find();) {
			missing.remove(m.group(1));
		}
		return missing.isEmpty();
	}
}
