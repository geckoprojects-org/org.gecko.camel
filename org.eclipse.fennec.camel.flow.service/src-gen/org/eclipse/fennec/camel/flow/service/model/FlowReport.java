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
package org.eclipse.fennec.camel.flow.service.model;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Flow Report</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * The state of one flow in the executor.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowId <em>Flow Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowVersion <em>Flow Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getState <em>State</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getSince <em>Since</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getMissing <em>Missing</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFailure <em>Failure</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getFlowReport()
 * @model
 * @generated
 */
@ProviderType
public interface FlowReport extends EObject {
	/**
	 * Returns the value of the '<em><b>Flow Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Flow Id</em>' attribute.
	 * @see #setFlowId(String)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getFlowReport_FlowId()
	 * @model required="true"
	 * @generated
	 */
	String getFlowId();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowId <em>Flow Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Flow Id</em>' attribute.
	 * @see #getFlowId()
	 * @generated
	 */
	void setFlowId(String value);

	/**
	 * Returns the value of the '<em><b>Flow Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Flow Version</em>' attribute.
	 * @see #setFlowVersion(String)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getFlowReport_FlowVersion()
	 * @model
	 * @generated
	 */
	String getFlowVersion();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowVersion <em>Flow Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Flow Version</em>' attribute.
	 * @see #getFlowVersion()
	 * @generated
	 */
	void setFlowVersion(String value);

	/**
	 * Returns the value of the '<em><b>State</b></em>' attribute.
	 * The literals are from the enumeration {@link org.eclipse.fennec.camel.flow.service.model.FlowRunState}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>State</em>' attribute.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowRunState
	 * @see #isSetState()
	 * @see #unsetState()
	 * @see #setState(FlowRunState)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getFlowReport_State()
	 * @model unsettable="true" required="true"
	 * @generated
	 */
	FlowRunState getState();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getState <em>State</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>State</em>' attribute.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowRunState
	 * @see #isSetState()
	 * @see #unsetState()
	 * @see #getState()
	 * @generated
	 */
	void setState(FlowRunState value);

	/**
	 * Unsets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getState <em>State</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isSetState()
	 * @see #getState()
	 * @see #setState(FlowRunState)
	 * @generated
	 */
	void unsetState();

	/**
	 * Returns whether the value of the '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getState <em>State</em>}' attribute is set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return whether the value of the '<em>State</em>' attribute is set.
	 * @see #unsetState()
	 * @see #getState()
	 * @see #setState(FlowRunState)
	 * @generated
	 */
	boolean isSetState();

	/**
	 * Returns the value of the '<em><b>Since</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Since when the flow is in its state (ISO-8601 instant); empty for UNKNOWN and DEPLOYED.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Since</em>' attribute.
	 * @see #setSince(String)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getFlowReport_Since()
	 * @model
	 * @generated
	 */
	String getSince();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getSince <em>Since</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Since</em>' attribute.
	 * @see #getSince()
	 * @generated
	 */
	void setSince(String value);

	/**
	 * Returns the value of the '<em><b>Missing</b></em>' attribute list.
	 * The list contents are of type {@link java.lang.String}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * WAITING: the requirements the flow still waits for.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Missing</em>' attribute list.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getFlowReport_Missing()
	 * @model
	 * @generated
	 */
	EList<String> getMissing();

	/**
	 * Returns the value of the '<em><b>Failure</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * FAILED: why.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Failure</em>' attribute.
	 * @see #setFailure(String)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getFlowReport_Failure()
	 * @model
	 * @generated
	 */
	String getFailure();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFailure <em>Failure</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Failure</em>' attribute.
	 * @see #getFailure()
	 * @generated
	 */
	void setFailure(String value);

} // FlowReport
