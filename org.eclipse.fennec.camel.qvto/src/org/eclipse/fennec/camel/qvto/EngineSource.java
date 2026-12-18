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

import java.util.function.Supplier;

import org.osgi.service.component.ComponentServiceObjects;

/**
 * Where an endpoint gets its engine: one instance per endpoint (the M2X engines are prototype
 * services that keep state, e.g. loaded documents), given back when the endpoint stops.
 */
interface EngineSource<T> {

	T get();

	void release(T engine);

	/** The prototype service of the engine (OSGi). */
	static <T> EngineSource<T> of(ComponentServiceObjects<T> serviceObjects) {
		return new EngineSource<>() {
			@Override
			public T get() {
				return serviceObjects.getService();
			}

			@Override
			public void release(T engine) {
				serviceObjects.ungetService(engine);
			}
		};
	}

	/** A factory (plain Java, tests). */
	static <T> EngineSource<T> of(Supplier<T> factory) {
		return new EngineSource<>() {
			@Override
			public T get() {
				return factory.get();
			}

			@Override
			public void release(T engine) {
				// nothing to give back
			}
		};
	}
}
