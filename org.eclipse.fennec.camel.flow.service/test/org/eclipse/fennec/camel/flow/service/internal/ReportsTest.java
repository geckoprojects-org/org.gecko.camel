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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.eclipse.fennec.camel.flow.runtime.FlowStatus;
import org.eclipse.fennec.camel.flow.service.model.FlowReport;
import org.eclipse.fennec.camel.flow.service.model.FlowRunState;
import org.junit.jupiter.api.Test;

class ReportsTest {

	private static final Instant SINCE = Instant.parse("2026-12-21T10:00:00Z");

	@Test
	void notDeployedAndNotRunning_isUnknown() {
		FlowReport report = Reports.of("x", null, null);
		assertEquals(FlowRunState.UNKNOWN, report.getState());
		assertTrue(report.isSetState(), "written in XMI although it is the default");
		assertNull(report.getFlowVersion());
	}

	@Test
	void deployedButNotReported_isDeployed() {
		FlowReport report = Reports.of("x", "1.0.0", null);
		assertEquals(FlowRunState.DEPLOYED, report.getState());
		assertEquals("1.0.0", report.getFlowVersion());
	}

	@Test
	void anOlderVersionRunning_theNewOneIsDeployed() {
		FlowReport report = Reports.of("x", "1.0.1", status("1.0.0", FlowState.RUNNING, List.of(), null));
		assertEquals(FlowRunState.DEPLOYED, report.getState());
		assertEquals("1.0.1", report.getFlowVersion());
	}

	@Test
	void waiting_namesWhatIsMissing() {
		FlowReport report = Reports.of("x", "1.0.0",
				status("1.0.0", FlowState.WAITING, List.of("camel.component kafka (route a)"), null));
		assertEquals(FlowRunState.WAITING, report.getState());
		assertEquals(List.of("camel.component kafka (route a)"), report.getMissing());
		assertEquals(SINCE.toString(), report.getSince());
	}

	@Test
	void failed_saysWhy() {
		FlowReport report = Reports.of("x", "1.0.0", status("1.0.0", FlowState.FAILED, List.of(), "boom"));
		assertEquals(FlowRunState.FAILED, report.getState());
		assertEquals("boom", report.getFailure());
	}

	@Test
	void runningButNoLongerDeployed_isReported() {
		FlowReport report = Reports.of("x", null, status("1.0.0", FlowState.RUNNING, List.of(), null));
		assertEquals(FlowRunState.RUNNING, report.getState());
		assertEquals("1.0.0", report.getFlowVersion());
	}

	@Test
	void everyStateHasALiteral() {
		for (FlowState state : FlowState.values()) {
			assertEquals(state.name(), Reports.of("x", "1", status("1", state, List.of(), null)).getState().getName());
		}
	}

	private static FlowStatus status(String version, FlowState state, List<String> missing, String failure) {
		return new FlowStatus() {

			@Override
			public String getFlowId() {
				return "x";
			}

			@Override
			public String getFlowVersion() {
				return version;
			}

			@Override
			public FlowState getState() {
				return state;
			}

			@Override
			public Instant getSince() {
				return SINCE;
			}

			@Override
			public List<String> getMissing() {
				return missing;
			}

			@Override
			public String getFailure() {
				return failure;
			}
		};
	}
}
