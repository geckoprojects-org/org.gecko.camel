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
package org.eclipse.fennec.camel.flow.service.internal;

import java.util.Objects;

import org.eclipse.fennec.camel.flow.runtime.FlowStatus;
import org.eclipse.fennec.camel.flow.service.model.FlowReport;
import org.eclipse.fennec.camel.flow.service.model.FlowRunState;
import org.eclipse.fennec.camel.flow.service.model.FlowServiceFactory;

/**
 * The report of a flow from what is deployed and what the executor says.
 */
final class Reports {

	private Reports() {
	}

	/**
	 * @param flowId the flow
	 * @param deployedVersion the version deployed, or null when the flow is not deployed
	 * @param status what the executor says, or null when it says nothing (yet)
	 */
	static FlowReport of(String flowId, String deployedVersion, FlowStatus status) {
		FlowReport report = FlowServiceFactory.eINSTANCE.createFlowReport();
		report.setFlowId(flowId);
		boolean reported = status != null
				&& (deployedVersion == null || Objects.equals(deployedVersion, status.getFlowVersion()));
		if (!reported) {
			// not deployed and not running, or a new version the executor has not reported yet
			report.setFlowVersion(deployedVersion);
			report.setState(deployedVersion == null ? FlowRunState.UNKNOWN : FlowRunState.DEPLOYED);
			return report;
		}
		report.setFlowVersion(status.getFlowVersion());
		report.setState(FlowRunState.get(status.getState().name()));
		if (status.getSince() != null) {
			report.setSince(status.getSince().toString());
		}
		report.getMissing().addAll(status.getMissing());
		report.setFailure(status.getFailure());
		return report;
	}
}
