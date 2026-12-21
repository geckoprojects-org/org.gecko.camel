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

import org.eclipse.fennec.camel.flow.service.model.DeployResult;
import org.eclipse.fennec.camel.flow.service.model.FlowServicePackage;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Deploy Result</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl#isAccepted <em>Accepted</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl#getFeatureId <em>Feature Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl#getFeatureVersion <em>Feature Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl#getFlowIds <em>Flow Ids</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl#getProblems <em>Problems</em>}</li>
 * </ul>
 *
 * @generated
 */
public class DeployResultImpl extends MinimalEObjectImpl.Container implements DeployResult {
	/**
	 * The default value of the '{@link #isAccepted() <em>Accepted</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isAccepted()
	 * @generated
	 * @ordered
	 */
	protected static final boolean ACCEPTED_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isAccepted() <em>Accepted</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isAccepted()
	 * @generated
	 * @ordered
	 */
	protected boolean accepted = ACCEPTED_EDEFAULT;

	/**
	 * This is true if the Accepted attribute has been set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	protected boolean acceptedESet;

	/**
	 * The default value of the '{@link #getFeatureId() <em>Feature Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFeatureId()
	 * @generated
	 * @ordered
	 */
	protected static final String FEATURE_ID_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getFeatureId() <em>Feature Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFeatureId()
	 * @generated
	 * @ordered
	 */
	protected String featureId = FEATURE_ID_EDEFAULT;

	/**
	 * The default value of the '{@link #getFeatureVersion() <em>Feature Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFeatureVersion()
	 * @generated
	 * @ordered
	 */
	protected static final String FEATURE_VERSION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getFeatureVersion() <em>Feature Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFeatureVersion()
	 * @generated
	 * @ordered
	 */
	protected String featureVersion = FEATURE_VERSION_EDEFAULT;

	/**
	 * The cached value of the '{@link #getFlowIds() <em>Flow Ids</em>}' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFlowIds()
	 * @generated
	 * @ordered
	 */
	protected EList<String> flowIds;

	/**
	 * The cached value of the '{@link #getProblems() <em>Problems</em>}' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getProblems()
	 * @generated
	 * @ordered
	 */
	protected EList<String> problems;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected DeployResultImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return FlowServicePackage.Literals.DEPLOY_RESULT;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isAccepted() {
		return accepted;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setAccepted(boolean newAccepted) {
		boolean oldAccepted = accepted;
		accepted = newAccepted;
		boolean oldAcceptedESet = acceptedESet;
		acceptedESet = true;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.DEPLOY_RESULT__ACCEPTED, oldAccepted, accepted, !oldAcceptedESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void unsetAccepted() {
		boolean oldAccepted = accepted;
		boolean oldAcceptedESet = acceptedESet;
		accepted = ACCEPTED_EDEFAULT;
		acceptedESet = false;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.UNSET, FlowServicePackage.DEPLOY_RESULT__ACCEPTED, oldAccepted, ACCEPTED_EDEFAULT, oldAcceptedESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isSetAccepted() {
		return acceptedESet;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getFeatureId() {
		return featureId;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setFeatureId(String newFeatureId) {
		String oldFeatureId = featureId;
		featureId = newFeatureId;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.DEPLOY_RESULT__FEATURE_ID, oldFeatureId, featureId));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getFeatureVersion() {
		return featureVersion;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setFeatureVersion(String newFeatureVersion) {
		String oldFeatureVersion = featureVersion;
		featureVersion = newFeatureVersion;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, FlowServicePackage.DEPLOY_RESULT__FEATURE_VERSION, oldFeatureVersion, featureVersion));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<String> getFlowIds() {
		if (flowIds == null) {
			flowIds = new EDataTypeUniqueEList<String>(String.class, this, FlowServicePackage.DEPLOY_RESULT__FLOW_IDS);
		}
		return flowIds;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<String> getProblems() {
		if (problems == null) {
			problems = new EDataTypeUniqueEList<String>(String.class, this, FlowServicePackage.DEPLOY_RESULT__PROBLEMS);
		}
		return problems;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case FlowServicePackage.DEPLOY_RESULT__ACCEPTED:
				return isAccepted();
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_ID:
				return getFeatureId();
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_VERSION:
				return getFeatureVersion();
			case FlowServicePackage.DEPLOY_RESULT__FLOW_IDS:
				return getFlowIds();
			case FlowServicePackage.DEPLOY_RESULT__PROBLEMS:
				return getProblems();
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
			case FlowServicePackage.DEPLOY_RESULT__ACCEPTED:
				setAccepted((Boolean)newValue);
				return;
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_ID:
				setFeatureId((String)newValue);
				return;
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_VERSION:
				setFeatureVersion((String)newValue);
				return;
			case FlowServicePackage.DEPLOY_RESULT__FLOW_IDS:
				getFlowIds().clear();
				getFlowIds().addAll((Collection<? extends String>)newValue);
				return;
			case FlowServicePackage.DEPLOY_RESULT__PROBLEMS:
				getProblems().clear();
				getProblems().addAll((Collection<? extends String>)newValue);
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
			case FlowServicePackage.DEPLOY_RESULT__ACCEPTED:
				unsetAccepted();
				return;
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_ID:
				setFeatureId(FEATURE_ID_EDEFAULT);
				return;
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_VERSION:
				setFeatureVersion(FEATURE_VERSION_EDEFAULT);
				return;
			case FlowServicePackage.DEPLOY_RESULT__FLOW_IDS:
				getFlowIds().clear();
				return;
			case FlowServicePackage.DEPLOY_RESULT__PROBLEMS:
				getProblems().clear();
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
			case FlowServicePackage.DEPLOY_RESULT__ACCEPTED:
				return isSetAccepted();
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_ID:
				return FEATURE_ID_EDEFAULT == null ? featureId != null : !FEATURE_ID_EDEFAULT.equals(featureId);
			case FlowServicePackage.DEPLOY_RESULT__FEATURE_VERSION:
				return FEATURE_VERSION_EDEFAULT == null ? featureVersion != null : !FEATURE_VERSION_EDEFAULT.equals(featureVersion);
			case FlowServicePackage.DEPLOY_RESULT__FLOW_IDS:
				return flowIds != null && !flowIds.isEmpty();
			case FlowServicePackage.DEPLOY_RESULT__PROBLEMS:
				return problems != null && !problems.isEmpty();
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
		result.append(" (accepted: ");
		if (acceptedESet) result.append(accepted); else result.append("<unset>");
		result.append(", featureId: ");
		result.append(featureId);
		result.append(", featureVersion: ");
		result.append(featureVersion);
		result.append(", flowIds: ");
		result.append(flowIds);
		result.append(", problems: ");
		result.append(problems);
		result.append(')');
		return result.toString();
	}

} //DeployResultImpl
