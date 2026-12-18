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
package org.eclipse.fennec.camel.demo;

import java.util.Map;

import org.apache.camel.Endpoint;
import org.apache.camel.support.DefaultComponent;

/**
 * Camel component {@value #SCHEME} with the endpoint {@code demo:person?invalidPercent=0}: a random
 * addressbook person as body (see {@link PersonEndpoint}).
 */
public class DemoComponent extends DefaultComponent {

	public static final String SCHEME = "demo";

	@Override
	protected Endpoint createEndpoint(String uri, String remaining, Map<String, Object> parameters) throws Exception {
		if (!"person".equals(remaining)) {
			throw new IllegalArgumentException("demo knows demo:person, not " + uri);
		}
		PersonEndpoint endpoint = new PersonEndpoint(uri, this);
		setProperties(endpoint, parameters);
		return endpoint;
	}
}
