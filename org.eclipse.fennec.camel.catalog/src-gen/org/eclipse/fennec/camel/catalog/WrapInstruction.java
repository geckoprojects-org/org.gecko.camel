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

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Wrap Instruction</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * bnd instructions used to wrap a plain jar, e.g. taken from the 'wrap:mvn:...$...' entry of a Karaf feature. Executed with bnd, without Karaf.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getSource <em>Source</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getInstructions <em>Instructions</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getOriginalDigest <em>Original Digest</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getWrapInstruction()
 * @model
 * @generated
 */
@ProviderType
public interface WrapInstruction extends EObject {
	/**
	 * Returns the value of the '<em><b>Source</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Original wrap URL, e.g. 'wrap:mvn:org.apache.kafka/kafka-clients/3.9.2$...'
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Source</em>' attribute.
	 * @see #setSource(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getWrapInstruction_Source()
	 * @model
	 * @generated
	 */
	String getSource();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getSource <em>Source</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Source</em>' attribute.
	 * @see #getSource()
	 * @generated
	 */
	void setSource(String value);

	/**
	 * Returns the value of the '<em><b>Instructions</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Entry}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * bnd headers and instructions (after the '$'), e.g. Bundle-SymbolicName, Export-Package
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Instructions</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getWrapInstruction_Instructions()
	 * @model containment="true"
	 * @generated
	 */
	EList<Entry> getInstructions();

	/**
	 * Returns the value of the '<em><b>Original Digest</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Digest of the unwrapped jar
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Original Digest</em>' attribute.
	 * @see #setOriginalDigest(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getWrapInstruction_OriginalDigest()
	 * @model
	 * @generated
	 */
	String getOriginalDigest();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getOriginalDigest <em>Original Digest</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Original Digest</em>' attribute.
	 * @see #getOriginalDigest()
	 * @generated
	 */
	void setOriginalDigest(String value);

} // WrapInstruction
