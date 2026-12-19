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
package org.eclipse.fennec.camel.persistence;

import java.util.Map;

import org.apache.camel.Endpoint;
import org.apache.camel.support.DefaultComponent;

/**
 * Camel component {@value #SCHEME}: {@code emf-repo:<repositoryId>?operation=save|delete|get|all|count|find}
 * (see {@link RepositoryEndpoint}).
 */
public class RepositoryComponent extends DefaultComponent {

	public static final String SCHEME = "emf-repo";

	private final Repositories repositories;

	RepositoryComponent(Repositories repositories) {
		this.repositories = repositories;
	}

	@Override
	protected Endpoint createEndpoint(String uri, String remaining, Map<String, Object> parameters) throws Exception {
		RepositoryEndpoint endpoint = new RepositoryEndpoint(uri, this, remaining, repositories);
		setProperties(endpoint, parameters);
		return endpoint;
	}
}
