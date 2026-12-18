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

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Unmarshal</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * Unmarshal the body with a data format.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.flow.Unmarshal#getDataFormat <em>Data Format</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.flow.FlowPackage#getUnmarshal()
 * @model
 * @generated
 */
@ProviderType
public interface Unmarshal extends Step {
	/**
	 * Returns the value of the '<em><b>Data Format</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Data Format</em>' containment reference.
	 * @see #setDataFormat(DataFormatRef)
	 * @see org.eclipse.fennec.camel.flow.FlowPackage#getUnmarshal_DataFormat()
	 * @model containment="true" required="true"
	 * @generated
	 */
	DataFormatRef getDataFormat();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.flow.Unmarshal#getDataFormat <em>Data Format</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Data Format</em>' containment reference.
	 * @see #getDataFormat()
	 * @generated
	 */
	void setDataFormat(DataFormatRef value);

} // Unmarshal
