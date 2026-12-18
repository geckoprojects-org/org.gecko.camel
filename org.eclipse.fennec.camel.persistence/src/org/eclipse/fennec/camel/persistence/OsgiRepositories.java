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
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.emf.ecore.EPackage;
import org.eclipse.fennec.emf.osgi.ResourceSetFactory;
import org.eclipse.fennec.persistence.repository.RepositoryConstants;
import org.eclipse.fennec.persistence.repository.api.Repository;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceObjects;
import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Repositories from the service registry: a Repository service with
 * {@code persistence.repository.id=<id>}. A repository is a prototype service (it owns a
 * non-thread-safe resource set), so every instance handed out comes from its ServiceObjects and goes
 * back there.
 */
final class OsgiRepositories implements Repositories {

	private final BundleContext context;
	private final ResourceSetFactory resourceSets;
	private final Map<String, ServiceTracker<Repository, ServiceObjects<Repository>>> trackers = new ConcurrentHashMap<>();
	private final Map<Repository, ServiceObjects<Repository>> handedOut = new ConcurrentHashMap<>();

	OsgiRepositories(BundleContext context, ResourceSetFactory resourceSets) {
		this.context = context;
		this.resourceSets = resourceSets;
	}

	private ServiceTracker<Repository, ServiceObjects<Repository>> tracker(String id) {
		return trackers.computeIfAbsent(id, key -> {
			try {
				String filter = "(&(objectClass=" + Repository.class.getName() + ")(" + RepositoryConstants.REPOSITORY_ID
						+ "=" + key + "))";
				ServiceTracker<Repository, ServiceObjects<Repository>> tracker = new ServiceTracker<>(context,
						FrameworkUtil.createFilter(filter), null) {
					@Override
					public ServiceObjects<Repository> addingService(ServiceReference<Repository> reference) {
						return context.getServiceObjects(reference);
					}

					@Override
					public void removedService(ServiceReference<Repository> reference, ServiceObjects<Repository> service) {
						// instances still handed out are given back by the framework with the service
					}
				};
				tracker.open();
				return tracker;
			} catch (InvalidSyntaxException e) {
				throw new IllegalArgumentException("Not a usable repository id: " + key, e);
			}
		});
	}

	@Override
	public Repository acquire(String repositoryId) {
		ServiceObjects<Repository> objects = tracker(repositoryId).getService();
		if (objects == null) {
			return null;
		}
		Repository repository = objects.getService();
		if (repository != null) {
			handedOut.put(repository, objects);
		}
		return repository;
	}

	@Override
	public void release(String repositoryId, Repository repository) {
		ServiceObjects<Repository> objects = handedOut.remove(repository);
		if (objects != null) {
			try {
				objects.ungetService(repository);
			} catch (IllegalStateException | IllegalArgumentException e) {
				// the service is gone already
			}
		}
	}

	@Override
	public EPackage.Registry packages() {
		return resourceSets.createResourceSet().getPackageRegistry();
	}

	void close() {
		trackers.values().forEach(ServiceTracker::close);
		trackers.clear();
	}
}
