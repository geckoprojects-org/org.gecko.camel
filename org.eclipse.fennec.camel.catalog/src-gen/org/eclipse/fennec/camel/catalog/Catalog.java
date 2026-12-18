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
 * A representation of the model object '<em><b>Catalog</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * Root of a catalog, built by the scanner from one repository.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getName <em>Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getVersion <em>Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getCamelVersion <em>Camel Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getGeneratedAt <em>Generated At</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getGenerator <em>Generator</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getRepositories <em>Repositories</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getArtifacts <em>Artifacts</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getComponents <em>Components</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getPlatforms <em>Platforms</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Catalog#getHulls <em>Hulls</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog()
 * @model
 * @generated
 */
@ProviderType
public interface Catalog extends EObject {
	/**
	 * Returns the value of the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Name of the catalog, e.g. 'camel-karaf-4.18.4'
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Name</em>' attribute.
	 * @see #setName(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Name()
	 * @model required="true"
	 * @generated
	 */
	String getName();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Catalog#getName <em>Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Name</em>' attribute.
	 * @see #getName()
	 * @generated
	 */
	void setName(String value);

	/**
	 * Returns the value of the '<em><b>Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Version of the catalog, given per release. A flow version can resolve differently against another catalog, so the feature of a flow records the catalog it was resolved against.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Version</em>' attribute.
	 * @see #setVersion(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Version()
	 * @model required="true"
	 * @generated
	 */
	String getVersion();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Catalog#getVersion <em>Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Version</em>' attribute.
	 * @see #getVersion()
	 * @generated
	 */
	void setVersion(String value);

	/**
	 * Returns the value of the '<em><b>Camel Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Camel version of the core and all components; a catalog never mixes Camel versions
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Camel Version</em>' attribute.
	 * @see #setCamelVersion(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_CamelVersion()
	 * @model required="true"
	 * @generated
	 */
	String getCamelVersion();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Catalog#getCamelVersion <em>Camel Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Camel Version</em>' attribute.
	 * @see #getCamelVersion()
	 * @generated
	 */
	void setCamelVersion(String value);

	/**
	 * Returns the value of the '<em><b>Generated At</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * When the scanner built this catalog
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Generated At</em>' attribute.
	 * @see #setGeneratedAt(Date)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_GeneratedAt()
	 * @model
	 * @generated
	 */
	Date getGeneratedAt();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Catalog#getGeneratedAt <em>Generated At</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Generated At</em>' attribute.
	 * @see #getGeneratedAt()
	 * @generated
	 */
	void setGeneratedAt(Date value);

	/**
	 * Returns the value of the '<em><b>Generator</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Scanner name and version that built this catalog
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Generator</em>' attribute.
	 * @see #setGenerator(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Generator()
	 * @model
	 * @generated
	 */
	String getGenerator();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Catalog#getGenerator <em>Generator</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Generator</em>' attribute.
	 * @see #getGenerator()
	 * @generated
	 */
	void setGenerator(String value);

	/**
	 * Returns the value of the '<em><b>Repositories</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Repository}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Repositories the artifacts come from
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Repositories</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Repositories()
	 * @model containment="true"
	 * @generated
	 */
	EList<Repository> getRepositories();

	/**
	 * Returns the value of the '<em><b>Artifacts</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Artifact}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * All artifacts of the catalog: Camel bundles, wrapped third-party jars and the bundles of the target platforms
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Artifacts</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Artifacts()
	 * @model containment="true"
	 * @generated
	 */
	EList<Artifact> getArtifacts();

	/**
	 * Returns the value of the '<em><b>Components</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.ComponentTwin}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Component, language and data format twins
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Components</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Components()
	 * @model containment="true"
	 * @generated
	 */
	EList<ComponentTwin> getComponents();

	/**
	 * Returns the value of the '<em><b>Platforms</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.TargetPlatform}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Target platforms (executor runtimes) the catalog resolves against
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Platforms</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Platforms()
	 * @model containment="true"
	 * @generated
	 */
	EList<TargetPlatform> getPlatforms();

	/**
	 * Returns the value of the '<em><b>Hulls</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.ComponentHull}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Optional cached hulls, one per component and platform, for the editor
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Hulls</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getCatalog_Hulls()
	 * @model containment="true"
	 * @generated
	 */
	EList<ComponentHull> getHulls();

} // Catalog
