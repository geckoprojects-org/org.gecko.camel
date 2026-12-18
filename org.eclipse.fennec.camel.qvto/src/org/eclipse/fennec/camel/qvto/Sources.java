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
package org.eclipse.fennec.camel.qvto;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.apache.camel.CamelContext;
import org.apache.camel.support.ResourceHelper;

/**
 * The text of the transformation an endpoint uses. A reference is either {@code property:<name>}, a property of the
 * flow (so the flow carries its sources in its XMI), or a Camel resource URI ({@code classpath:},
 * {@code file:}, {@code http:} ...). Without a reference, the property named like the endpoint.
 */
final class Sources {

	static final String PROPERTY = "property:";

	private Sources() {
	}

	static String resolve(CamelContext context, String reference, String name) throws IOException {
		String ref = reference == null || reference.isBlank() ? PROPERTY + name : reference;
		if (ref.startsWith(PROPERTY)) {
			String key = ref.substring(PROPERTY.length());
			return context.getPropertiesComponent().resolveProperty(key)
					.orElseThrow(() -> new IllegalArgumentException("No property " + key + " for " + name));
		}
		try (InputStream in = ResourceHelper.resolveMandatoryResourceAsInputStream(context, ref)) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}
}
