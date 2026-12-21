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
 * A representation of the model object '<em><b>Deploy Result</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * The outcome of deploy or withdraw. Accepted: the executor's feature was written and the deployer installs it. Not accepted: nothing changed, the problems say why (a flow that does not parse, a requirement the catalog cannot meet).
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#isAccepted <em>Accepted</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureId <em>Feature Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureVersion <em>Feature Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFlowIds <em>Flow Ids</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getProblems <em>Problems</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getDeployResult()
 * @model
 * @generated
 */
@ProviderType
public interface DeployResult extends EObject {
	/**
	 * Returns the value of the '<em><b>Accepted</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Accepted</em>' attribute.
	 * @see #isSetAccepted()
	 * @see #unsetAccepted()
	 * @see #setAccepted(boolean)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getDeployResult_Accepted()
	 * @model unsettable="true" required="true"
	 * @generated
	 */
	boolean isAccepted();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#isAccepted <em>Accepted</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Accepted</em>' attribute.
	 * @see #isSetAccepted()
	 * @see #unsetAccepted()
	 * @see #isAccepted()
	 * @generated
	 */
	void setAccepted(boolean value);

	/**
	 * Unsets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#isAccepted <em>Accepted</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isSetAccepted()
	 * @see #isAccepted()
	 * @see #setAccepted(boolean)
	 * @generated
	 */
	void unsetAccepted();

	/**
	 * Returns whether the value of the '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#isAccepted <em>Accepted</em>}' attribute is set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return whether the value of the '<em>Accepted</em>' attribute is set.
	 * @see #unsetAccepted()
	 * @see #isAccepted()
	 * @see #setAccepted(boolean)
	 * @generated
	 */
	boolean isSetAccepted();

	/**
	 * Returns the value of the '<em><b>Feature Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * The id of the executor's feature (group:artifact:version) as it is now, after an accepted call, or as it stays.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Feature Id</em>' attribute.
	 * @see #setFeatureId(String)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getDeployResult_FeatureId()
	 * @model
	 * @generated
	 */
	String getFeatureId();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureId <em>Feature Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Feature Id</em>' attribute.
	 * @see #getFeatureId()
	 * @generated
	 */
	void setFeatureId(String value);

	/**
	 * Returns the value of the '<em><b>Feature Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Feature Version</em>' attribute.
	 * @see #setFeatureVersion(String)
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getDeployResult_FeatureVersion()
	 * @model
	 * @generated
	 */
	String getFeatureVersion();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureVersion <em>Feature Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Feature Version</em>' attribute.
	 * @see #getFeatureVersion()
	 * @generated
	 */
	void setFeatureVersion(String value);

	/**
	 * Returns the value of the '<em><b>Flow Ids</b></em>' attribute list.
	 * The list contents are of type {@link java.lang.String}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * The flows the executor's feature holds.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Flow Ids</em>' attribute list.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getDeployResult_FlowIds()
	 * @model
	 * @generated
	 */
	EList<String> getFlowIds();

	/**
	 * Returns the value of the '<em><b>Problems</b></em>' attribute list.
	 * The list contents are of type {@link java.lang.String}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Readable reasons, one per problem; empty when accepted.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Problems</em>' attribute list.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#getDeployResult_Problems()
	 * @model
	 * @generated
	 */
	EList<String> getProblems();

} // DeployResult
