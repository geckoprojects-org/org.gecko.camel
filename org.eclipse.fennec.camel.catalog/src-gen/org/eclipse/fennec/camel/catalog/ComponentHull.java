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

import java.util.Date;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Component Hull</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * Cached hull of a component on a platform: the artifacts a resolve of this component alone adds to the platform. Only for the editor; a deployment always resolves the concrete flow, hulls are never added up.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentHull#getComponent <em>Component</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentHull#getPlatform <em>Platform</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentHull#getArtifacts <em>Artifacts</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentHull#getResolvedAt <em>Resolved At</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentHull#getResolver <em>Resolver</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentHull()
 * @model
 * @generated
 */
@ProviderType
public interface ComponentHull extends EObject {
	/**
	 * Returns the value of the '<em><b>Component</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Component</em>' reference.
	 * @see #setComponent(ComponentTwin)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentHull_Component()
	 * @model required="true"
	 * @generated
	 */
	ComponentTwin getComponent();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getComponent <em>Component</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Component</em>' reference.
	 * @see #getComponent()
	 * @generated
	 */
	void setComponent(ComponentTwin value);

	/**
	 * Returns the value of the '<em><b>Platform</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Platform</em>' reference.
	 * @see #setPlatform(TargetPlatform)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentHull_Platform()
	 * @model required="true"
	 * @generated
	 */
	TargetPlatform getPlatform();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getPlatform <em>Platform</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Platform</em>' reference.
	 * @see #getPlatform()
	 * @generated
	 */
	void setPlatform(TargetPlatform value);

	/**
	 * Returns the value of the '<em><b>Artifacts</b></em>' reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Artifact}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Artifacts</em>' reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentHull_Artifacts()
	 * @model
	 * @generated
	 */
	EList<Artifact> getArtifacts();

	/**
	 * Returns the value of the '<em><b>Resolved At</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Resolved At</em>' attribute.
	 * @see #setResolvedAt(Date)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentHull_ResolvedAt()
	 * @model
	 * @generated
	 */
	Date getResolvedAt();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getResolvedAt <em>Resolved At</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Resolved At</em>' attribute.
	 * @see #getResolvedAt()
	 * @generated
	 */
	void setResolvedAt(Date value);

	/**
	 * Returns the value of the '<em><b>Resolver</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Resolver implementation that computed the hull
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Resolver</em>' attribute.
	 * @see #setResolver(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentHull_Resolver()
	 * @model
	 * @generated
	 */
	String getResolver();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getResolver <em>Resolver</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Resolver</em>' attribute.
	 * @see #getResolver()
	 * @generated
	 */
	void setResolver(String value);

} // ComponentHull
