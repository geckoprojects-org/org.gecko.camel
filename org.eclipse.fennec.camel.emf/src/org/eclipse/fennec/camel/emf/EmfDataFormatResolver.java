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
package org.eclipse.fennec.camel.emf;

import org.apache.camel.CamelContext;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.spi.DataFormatResolver;
import org.eclipse.fennec.emf.osgi.ResourceSetFactory;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * Makes the data format {@value EmfDataFormat#NAME} known to Camel in OSGi: a DataFormatResolver
 * service with {@code dataformat=emf}, which OsgiDefaultCamelContext asks for data formats by name
 * (camel-core-osgi registers the same kind of service for the data formats of component bundles).
 * Present only while a ResourceSetFactory is.
 */
@Component(property = "dataformat=" + EmfDataFormat.NAME)
public class EmfDataFormatResolver implements DataFormatResolver {

	private final ResourceSetFactory resourceSetFactory;

	@Activate
	public EmfDataFormatResolver(@Reference ResourceSetFactory resourceSetFactory) {
		this.resourceSetFactory = resourceSetFactory;
	}

	@Override
	public DataFormat createDataFormat(String name, CamelContext context) {
		return EmfDataFormat.NAME.equals(name) ? new EmfDataFormat(resourceSetFactory) : null;
	}
}
