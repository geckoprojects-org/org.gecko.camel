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
package org.eclipse.fennec.camel.m2t;

import java.util.Map;

import org.apache.camel.Endpoint;
import org.apache.camel.support.DefaultComponent;
import org.eclipse.fennec.m2x.m2t.api.M2tEngine;

/**
 * Camel component {@value #SCHEME}: {@code m2t:<module>?source=<reference>&template=<name>}
 * generates text from the body (see {@link M2tEndpoint}).
 */
public class M2tComponent extends DefaultComponent {

	public static final String SCHEME = "m2t";

	private final EngineSource<M2tEngine> engines;

	M2tComponent(EngineSource<M2tEngine> engines) {
		this.engines = engines;
	}

	@Override
	protected Endpoint createEndpoint(String uri, String remaining, Map<String, Object> parameters) throws Exception {
		M2tEndpoint endpoint = new M2tEndpoint(uri, this, remaining, engines);
		setProperties(endpoint, parameters);
		return endpoint;
	}
}
