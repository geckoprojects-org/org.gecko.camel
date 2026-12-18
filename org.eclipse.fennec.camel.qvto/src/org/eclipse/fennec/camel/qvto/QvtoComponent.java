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

import java.util.Map;

import org.apache.camel.Endpoint;
import org.apache.camel.support.DefaultComponent;
import org.eclipse.fennec.m2x.qvto.api.QvtoEngine;

/**
 * Camel component {@value #SCHEME}: {@code qvto:<transformation>?source=<reference>} runs a QVT
 * Operational transformation on the body (see {@link QvtoEndpoint}).
 */
public class QvtoComponent extends DefaultComponent {

	public static final String SCHEME = "qvto";

	private final EngineSource<QvtoEngine> engines;

	QvtoComponent(EngineSource<QvtoEngine> engines) {
		this.engines = engines;
	}

	@Override
	protected Endpoint createEndpoint(String uri, String remaining, Map<String, Object> parameters) throws Exception {
		QvtoEndpoint endpoint = new QvtoEndpoint(uri, this, remaining, engines);
		setProperties(endpoint, parameters);
		return endpoint;
	}
}
