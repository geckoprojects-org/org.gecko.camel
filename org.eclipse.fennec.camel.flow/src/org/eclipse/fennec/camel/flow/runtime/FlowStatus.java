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
package org.eclipse.fennec.camel.flow.runtime;

import java.time.Instant;
import java.util.List;

import org.osgi.annotation.versioning.ProviderType;

/**
 * The status of one flow, registered by the executor as a service for as long as the flow is
 * configured. Its service properties follow the state, so a consumer can filter, e.g.
 * {@code (&(flow.id=kafka-roundtrip)(flow.state=RUNNING))}. While the flow runs, the executor also
 * registers an {@code org.osgi.service.condition.Condition} with the id {@link #conditionId(String)}.
 */
@ProviderType
public interface FlowStatus {

	/** Service property: the id of the flow. */
	String FLOW_ID = "flow.id";
	/** Service property: the version of the flow. */
	String FLOW_VERSION = "flow.version";
	/** Service property: the {@link FlowState} as text. */
	String FLOW_STATE = "flow.state";

	/**
	 * The {@code osgi.condition.id} of the condition that is present while the flow runs.
	 */
	static String conditionId(String flowId) {
		return "org.eclipse.fennec.camel.flow~" + flowId;
	}

	String getFlowId();

	String getFlowVersion();

	FlowState getState();

	/**
	 * Since when the flow is in its state.
	 */
	Instant getSince();

	/**
	 * The requirements that are not present (WAITING, or FAILED because they did not arrive), as
	 * {@code namespace name (usage)}; empty otherwise.
	 */
	List<String> getMissing();

	/**
	 * Why the flow failed (FAILED), or null.
	 */
	String getFailure();
}
