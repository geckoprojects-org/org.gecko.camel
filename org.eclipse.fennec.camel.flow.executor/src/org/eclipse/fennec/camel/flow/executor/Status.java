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
package org.eclipse.fennec.camel.flow.executor;

import java.time.Instant;
import java.util.List;

import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.eclipse.fennec.camel.flow.runtime.FlowStatus;

/**
 * An immutable status of a flow.
 */
record Status(String flowId, String flowVersion, FlowState state, Instant since, List<String> missing, String failure)
		implements FlowStatus {

	Status {
		missing = List.copyOf(missing);
	}

	@Override
	public String getFlowId() {
		return flowId;
	}

	@Override
	public String getFlowVersion() {
		return flowVersion;
	}

	@Override
	public FlowState getState() {
		return state;
	}

	@Override
	public Instant getSince() {
		return since;
	}

	@Override
	public List<String> getMissing() {
		return missing;
	}

	@Override
	public String getFailure() {
		return failure;
	}
}
