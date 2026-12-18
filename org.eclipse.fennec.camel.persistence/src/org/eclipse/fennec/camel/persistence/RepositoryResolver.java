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

import org.apache.camel.CamelContext;
import org.apache.camel.spi.ComponentResolver;
import org.eclipse.fennec.emf.osgi.ResourceSetFactory;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * Makes the component emf-repo known to Camel in OSGi: a ComponentResolver (component=emf-repo)
 * service, the kind camel-core-osgi registers for component bundles. The repositories themselves are
 * configured in the runtime (Configuration Admin: data source, mapping, persistence unit,
 * fennec.repository.jpa); an endpoint uses the one with its id.
 */
@Component(property = "component=" + RepositoryComponent.SCHEME)
public class RepositoryResolver implements ComponentResolver {

	private final OsgiRepositories repositories;

	@Activate
	public RepositoryResolver(BundleContext context, @Reference ResourceSetFactory resourceSets) {
		this.repositories = new OsgiRepositories(context, resourceSets);
	}

	@Deactivate
	void deactivate() {
		repositories.close();
	}

	@Override
	public RepositoryComponent resolveComponent(String name, CamelContext context) {
		return RepositoryComponent.SCHEME.equals(name) ? new RepositoryComponent(repositories) : null;
	}
}
