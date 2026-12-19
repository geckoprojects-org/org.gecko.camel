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
package org.eclipse.fennec.camel.ddsr;

import java.util.Map;

import org.apache.camel.Endpoint;
import org.apache.camel.support.DefaultComponent;
import org.apache.camel.util.PropertiesHelper;

/**
 * Camel component {@value #SCHEME}: {@code ddsr:<interface>/<operation>?arg.<parameter>=<simple>}
 * (see {@link DdsrEndpoint}).
 */
public class DdsrComponent extends DefaultComponent {

	public static final String SCHEME = "ddsr";

	/** The prefix of the endpoint parameters that map an argument (a simple expression each). */
	public static final String ARGUMENT_PREFIX = "arg.";

	private final Ddsr ddsr;

	DdsrComponent(Ddsr ddsr) {
		this.ddsr = ddsr;
	}

	@Override
	protected Endpoint createEndpoint(String uri, String remaining, Map<String, Object> parameters) throws Exception {
		int slash = remaining.indexOf('/');
		if (slash <= 0 || slash == remaining.length() - 1 || remaining.indexOf('/', slash + 1) >= 0) {
			throw new IllegalArgumentException("ddsr:<interface>/<operation> expected, not ddsr:" + remaining);
		}
		Map<String, Object> arguments = PropertiesHelper.extractProperties(parameters, ARGUMENT_PREFIX);
		DdsrEndpoint endpoint = new DdsrEndpoint(uri, this, remaining.substring(0, slash), remaining.substring(slash + 1),
				arguments, ddsr);
		setProperties(endpoint, parameters);
		return endpoint;
	}
}
