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
package org.eclipse.fennec.camel.catalog;

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Requirement</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * A requirement, 1:1 from the manifest, or a functional requirement derived from a flow. Maps onto org.osgi.resource.Requirement; the filter is the 'filter' directive.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Requirement#getResource <em>Resource</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getRequirement()
 * @model
 * @generated
 */
@ProviderType
public interface Requirement extends Namespaced {
	/**
	 * Returns the value of the '<em><b>Resource</b></em>' container reference.
	 * It is bidirectional and its opposite is '{@link org.eclipse.fennec.camel.catalog.Artifact#getRequirements <em>Requirements</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Declaring artifact; empty for requirements derived from a flow
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Resource</em>' container reference.
	 * @see #setResource(Artifact)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getRequirement_Resource()
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getRequirements
	 * @model opposite="requirements" transient="false"
	 * @generated
	 */
	Artifact getResource();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Requirement#getResource <em>Resource</em>}' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Resource</em>' container reference.
	 * @see #getResource()
	 * @generated
	 */
	void setResource(Artifact value);

} // Requirement
