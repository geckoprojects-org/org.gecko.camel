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

import java.util.List;

import org.apache.camel.CamelException;

/**
 * A body violates the invariants of an ocl endpoint that fails on invalid bodies.
 */
public class OclValidationException extends CamelException {

	private static final long serialVersionUID = 1L;

	private final List<String> violations;

	public OclValidationException(String endpoint, List<String> violations) {
		super("Invalid for ocl:" + endpoint + ": " + violations);
		this.violations = List.copyOf(violations);
	}

	public List<String> getViolations() {
		return violations;
	}
}
