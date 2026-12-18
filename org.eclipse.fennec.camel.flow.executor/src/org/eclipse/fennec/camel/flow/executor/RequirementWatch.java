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

import java.util.List;
import java.util.function.Function;

import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;

/**
 * Watches the requirements of one flow: which are missing right now. Tells its listener (given to
 * the {@link Factory}) whenever one comes or goes.
 */
interface RequirementWatch extends AutoCloseable {

	/**
	 * Opens a watch over the given requirements; the Runnable is called on every change.
	 */
	interface Factory {
		RequirementWatch open(List<FunctionalRequirement> requirements, Runnable onChange);
	}

	/**
	 * The requirements that are not present now, in the order of the flow.
	 */
	List<FunctionalRequirement> missing();

	@Override
	void close();

	/**
	 * Text of a requirement for status and log: {@code namespace name (usage)}.
	 */
	Function<FunctionalRequirement, String> DESCRIBE = r -> r.namespace() + " " + r.name() + " (" + r.usage() + ")";
}
