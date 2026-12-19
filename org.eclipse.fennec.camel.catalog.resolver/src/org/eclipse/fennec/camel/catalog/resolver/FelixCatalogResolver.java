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
package org.eclipse.fennec.camel.catalog.resolver;

import org.apache.felix.resolver.Logger;
import org.apache.felix.resolver.ResolverImpl;

/**
 * {@link CatalogResolver} with the Felix resolver, for plain Java (scanner, tests, tools). In OSGi
 * prefer {@link OsgiCatalogResolver} with the runtime's resolver service; the Felix import of this
 * bundle is optional.
 */
public class FelixCatalogResolver extends OsgiCatalogResolver {

	public FelixCatalogResolver() {
		super(new ResolverImpl(new Logger(Logger.LOG_ERROR)));
	}
}
