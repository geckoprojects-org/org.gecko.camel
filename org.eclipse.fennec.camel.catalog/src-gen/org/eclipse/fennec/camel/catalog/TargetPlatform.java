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
 * A representation of the model object '<em><b>Target Platform</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * Twin of the system capabilities of an executor: framework, JRE and the base feature (camel-core, nslm, component infrastructure, executor service).
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getName <em>Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getFramework <em>Framework</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getExecutionEnvironment <em>Execution Environment</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getSystemCapabilities <em>System Capabilities</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getBaseFeature <em>Base Feature</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getTargetPlatform()
 * @model
 * @generated
 */
@ProviderType
public interface TargetPlatform extends EObject {
	/**
	 * Returns the value of the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Name</em>' attribute.
	 * @see #setName(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getTargetPlatform_Name()
	 * @model id="true" required="true"
	 * @generated
	 */
	String getName();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getName <em>Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Name</em>' attribute.
	 * @see #getName()
	 * @generated
	 */
	void setName(String value);

	/**
	 * Returns the value of the '<em><b>Framework</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * e.g. org.apache.felix.framework 7.0.5
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Framework</em>' attribute.
	 * @see #setFramework(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getTargetPlatform_Framework()
	 * @model
	 * @generated
	 */
	String getFramework();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getFramework <em>Framework</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Framework</em>' attribute.
	 * @see #getFramework()
	 * @generated
	 */
	void setFramework(String value);

	/**
	 * Returns the value of the '<em><b>Execution Environment</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * e.g. JavaSE-21
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Execution Environment</em>' attribute.
	 * @see #setExecutionEnvironment(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getTargetPlatform_ExecutionEnvironment()
	 * @model
	 * @generated
	 */
	String getExecutionEnvironment();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getExecutionEnvironment <em>Execution Environment</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Execution Environment</em>' attribute.
	 * @see #getExecutionEnvironment()
	 * @generated
	 */
	void setExecutionEnvironment(String value);

	/**
	 * Returns the value of the '<em><b>System Capabilities</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Capability}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Capabilities of the system bundle (packages of the JRE, osgi.ee, osgi.native ...)
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>System Capabilities</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getTargetPlatform_SystemCapabilities()
	 * @model containment="true"
	 * @generated
	 */
	EList<Capability> getSystemCapabilities();

	/**
	 * Returns the value of the '<em><b>Base Feature</b></em>' reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Artifact}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Artifacts every executor of this platform starts with
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Base Feature</em>' reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getTargetPlatform_BaseFeature()
	 * @model
	 * @generated
	 */
	EList<Artifact> getBaseFeature();

} // TargetPlatform
