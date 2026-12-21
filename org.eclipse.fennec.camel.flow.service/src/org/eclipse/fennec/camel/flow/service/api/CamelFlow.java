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
package org.eclipse.fennec.camel.flow.service.api;

import java.util.List;

import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.service.model.DeployResult;
import org.eclipse.fennec.camel.flow.service.model.FlowReport;
import org.osgi.annotation.versioning.ProviderType;

/**
 * The flows of one executor, as a DDSR service: exported through Remote Service Admin, the contract
 * {@code CamelFlow} is derived from this interface (parameter names from {@code -parameters}).
 * <p>
 * An executor runs all its flows from one feature. {@link #deploy(Flow)} and {@link #withdraw(String)}
 * resolve the flows against the catalog and write that feature; the deployer of the executor installs
 * it. Variables hold per feature, their values are the executor's ({@code variables.json}).
 */
@ProviderType
public interface CamelFlow {

	/** The version of the contract. */
	String CONTRACT_VERSION = "1.0.0";

	/**
	 * Deploys a flow, or replaces the flow with the same id. Over REST the flow is the body of the call
	 * (camel-flow XMI, {@code http://fennec.eclipse.org/camel/flow/1.0}).
	 *
	 * @param flow the flow; its id names it
	 * @return accepted with the feature now written, or not accepted with the problems (the feature
	 *         stays)
	 */
	DeployResult deploy(Flow flow);

	/**
	 * Takes a flow out of the executor's feature; without flows the feature is removed.
	 *
	 * @param flowId the id of the flow
	 * @return accepted, or not accepted when the flow is not deployed
	 */
	DeployResult withdraw(String flowId);

	/**
	 * The state of a flow: UNKNOWN when it is not deployed, DEPLOYED until the executor reports it.
	 *
	 * @param flowId the id of the flow
	 */
	FlowReport status(String flowId);

	/**
	 * The state of every deployed flow, and of flows the executor still runs without being deployed
	 * here.
	 */
	List<FlowReport> flows();

	/**
	 * The catalog flows are resolved against, as {@code <name>:<version>} (e.g.
	 * {@code camel:4.18.4}): a client checks that its palette was made from the same catalog.
	 */
	String catalogVersion();
}
