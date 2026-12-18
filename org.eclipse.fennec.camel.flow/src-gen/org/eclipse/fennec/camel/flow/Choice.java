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
package org.eclipse.fennec.camel.flow;

import org.eclipse.emf.common.util.EList;

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Choice</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * Content-based router.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.flow.Choice#getWhens <em>Whens</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.Choice#getOtherwise <em>Otherwise</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.flow.FlowPackage#getChoice()
 * @model
 * @generated
 */
@ProviderType
public interface Choice extends Step {
	/**
	 * Returns the value of the '<em><b>Whens</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.flow.When}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Whens</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.flow.FlowPackage#getChoice_Whens()
	 * @model containment="true"
	 * @generated
	 */
	EList<When> getWhens();

	/**
	 * Returns the value of the '<em><b>Otherwise</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.flow.Step}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Otherwise</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.flow.FlowPackage#getChoice_Otherwise()
	 * @model containment="true"
	 * @generated
	 */
	EList<Step> getOtherwise();

} // Choice
