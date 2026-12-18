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
package org.eclipse.fennec.camel.ocl;

import java.util.Map;

import org.apache.camel.Endpoint;
import org.apache.camel.support.DefaultComponent;
import org.eclipse.fennec.m2x.ocl.api.OclEngine;

/**
 * Camel component {@value #SCHEME}: {@code ocl:<name>?document=<reference>&failOnInvalid=false}
 * validates the body against a Complete OCL document (see {@link OclEndpoint}).
 */
public class OclComponent extends DefaultComponent {

	public static final String SCHEME = "ocl";

	private final EngineSource<OclEngine> engines;

	OclComponent(EngineSource<OclEngine> engines) {
		this.engines = engines;
	}

	@Override
	protected Endpoint createEndpoint(String uri, String remaining, Map<String, Object> parameters) throws Exception {
		OclEndpoint endpoint = new OclEndpoint(uri, this, remaining, engines);
		setProperties(endpoint, parameters);
		return endpoint;
	}
}
