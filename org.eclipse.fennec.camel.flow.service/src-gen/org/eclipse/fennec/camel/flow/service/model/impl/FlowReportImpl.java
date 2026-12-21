/*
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
 *      Mark Hoffmann - initial API and implementation
 */
package org.eclipse.fennec.camel.flow.service.model.impl;

import java.util.Collection;

import org.eclipse.emf.common.notify.Notification;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;

import org.eclipse.emf.ecore.impl.ENotificationImpl;
import org.eclipse.emf.ecore.impl.MinimalEObjectImpl;

import org.eclipse.emf.ecore.util.EDataTypeUniqueEList;

import org.eclipse.fennec.camel.flow.service.model.FlowReport;
import org.eclipse.fennec.camel.flow.service.model.FlowRunState;
import org.eclipse.fennec.camel.flow.service.model.FlowServicePackage;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Flow Report</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl#getFlowId <em>Flow Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl#getFlowVersion <em>Flow Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl#getState <em>State</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl#getSince <em>Since</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl#getMissing <em>Missing</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl#getFailure <em>Failure</em>}</li>
 * </ul>
 *
 * @generated
 */
public class FlowReportImpl extends MinimalEObjectImpl.Container implements FlowReport {
	/**
	 * The default value of the '{@link #getFlowId() <em>Flow Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFlowId()
	 * @generated
	 * @ordered
	 */
	protected static final String FLOW_ID_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getFlowId() <em>Flow Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFlowId()
	 * @generated
	 * @ordered
	 */
	protected String flowId = FLOW_ID_EDEFAULT;

	/**
	 * The default value of the '{@link #getFlowVersion() <em>Flow Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFlowVersion()
	 * @generated
	 * @ordered
	 */
	protected static final String FLOW_VERSION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getFlowVersion() <em>Flow Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFlowVersion()
	 * @generated
	 * @ordered
	 */
	protected String flowVersion = FLOW_VERSION_EDEFAULT;

	/**
	 * The default value of the '{@link #getState() <em>State</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getState()
	 * @generated
	 * @ordered
	 */
	protected static final FlowRunState STATE_EDEFAULT = FlowRunState.UNKNOWN;

	/**
	 * The cached value of the '{@link #getState() <em>State</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getState()
	 * @generated
	 * @ordered
	 */
	protected FlowRunState state = STATE_EDEFAULT;

	/**
	 * This is true if the State attribute has been set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	protected boolean stateESet;

	/**
	 * The default value of the '{@link #getSince() <em>Since</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSince()
	 * @generated
	 * @ordered
	 */
	protected static final String SINCE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getSince() <em>Since</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSince()
	 * @generated
	 * @ordered
	 */
	protected String since = SINCE_EDEFAULT;

	/**
	 * The cached value of the '{@link #getMissing() <em>Missing</em>}' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getMissing()
	 * @generated
	 * @ordered
	 */
	protected EList<String> missing;

	/**
	 * The default value of the '{@link #getFailure() <em>Failure</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFailure()
	 * @generated
	 * @ordered
	 */
	protected static final String FAILURE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getFailure() <em>Failure</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFailure()
	 * @generated
	 * @ordered
	 */
	protected String failure = FAILURE_EDEFAULT;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected FlowReportImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return FlowServicePackage.Literals.FLOW_REPORT;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getFlowId() {
		return flowId;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setFlowId(String newFlowId) {
		String oldFlowId = flowId;
		flowId = newFlowId;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.FLOW_REPORT__FLOW_ID, oldFlowId, flowId));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getFlowVersion() {
		return flowVersion;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setFlowVersion(String newFlowVersion) {
		String oldFlowVersion = flowVersion;
		flowVersion = newFlowVersion;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.FLOW_REPORT__FLOW_VERSION, oldFlowVersion, flowVersion));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public FlowRunState getState() {
		return state;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setState(FlowRunState newState) {
		FlowRunState oldState = state;
		state = newState == null ? STATE_EDEFAULT : newState;
		boolean oldStateESet = stateESet;
		stateESet = true;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.FLOW_REPORT__STATE, oldState, state, !oldStateESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void unsetState() {
		FlowRunState oldState = state;
		boolean oldStateESet = stateESet;
		state = STATE_EDEFAULT;
		stateESet = false;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.UNSET, FlowServicePackage.FLOW_REPORT__STATE, oldState, STATE_EDEFAULT, oldStateESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isSetState() {
		return stateESet;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getSince() {
		return since;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSince(String newSince) {
		String oldSince = since;
		since = newSince;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.FLOW_REPORT__SINCE, oldSince, since));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<String> getMissing() {
		if (missing == null) {
			missing = new EDataTypeUniqueEList<String>(String.class, this, FlowServicePackage.FLOW_REPORT__MISSING);
		}
		return missing;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getFailure() {
		return failure;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setFailure(String newFailure) {
		String oldFailure = failure;
		failure = newFailure;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.FLOW_REPORT__FAILURE, oldFailure, failure));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case FlowServicePackage.FLOW_REPORT__FLOW_ID:
				return getFlowId();
			case FlowServicePackage.FLOW_REPORT__FLOW_VERSION:
				return getFlowVersion();
			case FlowServicePackage.FLOW_REPORT__STATE:
				return getState();
			case FlowServicePackage.FLOW_REPORT__SINCE:
				return getSince();
			case FlowServicePackage.FLOW_REPORT__MISSING:
				return getMissing();
			case FlowServicePackage.FLOW_REPORT__FAILURE:
				return getFailure();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case FlowServicePackage.FLOW_REPORT__FLOW_ID:
				setFlowId((String)newValue);
				return;
			case FlowServicePackage.FLOW_REPORT__FLOW_VERSION:
				setFlowVersion((String)newValue);
				return;
			case FlowServicePackage.FLOW_REPORT__STATE:
				setState((FlowRunState)newValue);
				return;
			case FlowServicePackage.FLOW_REPORT__SINCE:
				setSince((String)newValue);
				return;
			case FlowServicePackage.FLOW_REPORT__MISSING:
				getMissing().clear();
				getMissing().addAll((Collection<? extends String>)newValue);
				return;
			case FlowServicePackage.FLOW_REPORT__FAILURE:
				setFailure((String)newValue);
				return;
		}
		super.eSet(featureID, newValue);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eUnset(int featureID) {
		switch (featureID) {
			case FlowServicePackage.FLOW_REPORT__FLOW_ID:
				setFlowId(FLOW_ID_EDEFAULT);
				return;
			case FlowServicePackage.FLOW_REPORT__FLOW_VERSION:
				setFlowVersion(FLOW_VERSION_EDEFAULT);
				return;
			case FlowServicePackage.FLOW_REPORT__STATE:
				unsetState();
				return;
			case FlowServicePackage.FLOW_REPORT__SINCE:
				setSince(SINCE_EDEFAULT);
				return;
			case FlowServicePackage.FLOW_REPORT__MISSING:
				getMissing().clear();
				return;
			case FlowServicePackage.FLOW_REPORT__FAILURE:
				setFailure(FAILURE_EDEFAULT);
				return;
		}
		super.eUnset(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean eIsSet(int featureID) {
		switch (featureID) {
			case FlowServicePackage.FLOW_REPORT__FLOW_ID:
				return FLOW_ID_EDEFAULT == null ? flowId != null : !FLOW_ID_EDEFAULT.equals(flowId);
			case FlowServicePackage.FLOW_REPORT__FLOW_VERSION:
				return FLOW_VERSION_EDEFAULT == null ? flowVersion != null : !FLOW_VERSION_EDEFAULT.equals(flowVersion);
			case FlowServicePackage.FLOW_REPORT__STATE:
				return isSetState();
			case FlowServicePackage.FLOW_REPORT__SINCE:
				return SINCE_EDEFAULT == null ? since != null : !SINCE_EDEFAULT.equals(since);
			case FlowServicePackage.FLOW_REPORT__MISSING:
				return missing != null && !missing.isEmpty();
			case FlowServicePackage.FLOW_REPORT__FAILURE:
				return FAILURE_EDEFAULT == null ? failure != null : !FAILURE_EDEFAULT.equals(failure);
		}
		return super.eIsSet(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String toString() {
		if (eIsProxy()) return super.toString();

		StringBuilder result = new StringBuilder(super.toString());
		result.append(" (flowId: ");
		result.append(flowId);
		result.append(", flowVersion: ");
		result.append(flowVersion);
		result.append(", state: ");
		if (stateESet) result.append(state); else result.append("<unset>");
		result.append(", since: ");
		result.append(since);
		result.append(", missing: ");
		result.append(missing);
		result.append(", failure: ");
		result.append(failure);
		result.append(')');
		return result.toString();
	}

} //FlowReportImpl
