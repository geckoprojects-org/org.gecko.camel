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

/**
 * Where a flow stands.
 */
public enum FlowState {

	/** Not every component, language, data format or model the flow needs is present yet. */
	WAITING,
	/** The routes of the flow run. */
	RUNNING,
	/**
	 * The flow could not start: its requirements did not arrive in time, or Camel refused the routes.
	 * It still starts when its requirements arrive later or a new configuration comes.
	 */
	FAILED,
	/** The executor stopped the flow: its configuration is gone. */
	STOPPED
}
