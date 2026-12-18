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

import org.eclipse.emf.ecore.EPackage;
import org.eclipse.fennec.persistence.repository.api.Repository;

/**
 * Where the endpoints of a component get their repositories and models from (OSGi: the service
 * registry; plain Java: tests).
 */
interface Repositories {

	/**
	 * A repository instance for the use of one thread at a time, or null if there is no repository
	 * with this id (yet). Give it back with {@link #release}.
	 */
	Repository acquire(String repositoryId);

	void release(String repositoryId, Repository repository);

	/** The models known to the runtime, to find EClasses by namespace URI. */
	EPackage.Registry packages();

	/** Gives back what is still held for a repository id (endpoint stopped). */
	default void close(String repositoryId) {
	}
}
