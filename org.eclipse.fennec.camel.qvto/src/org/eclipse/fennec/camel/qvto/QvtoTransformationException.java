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

import java.util.List;

import org.apache.camel.CamelException;

/**
 * A transformation of a qvto endpoint failed.
 */
public class QvtoTransformationException extends CamelException {

	private static final long serialVersionUID = 1L;

	private final List<String> diagnostics;

	public QvtoTransformationException(String transformation, List<String> diagnostics) {
		super("Transformation " + transformation + " failed: " + diagnostics);
		this.diagnostics = List.copyOf(diagnostics);
	}

	public List<String> getDiagnostics() {
		return diagnostics;
	}
}
