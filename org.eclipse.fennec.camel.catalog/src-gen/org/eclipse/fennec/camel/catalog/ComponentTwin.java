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
 * A representation of the model object '<em><b>Component Twin</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * Twin of a Camel component, language or data format, filled from the Camel metadata of its artifact (component.properties and the JSON read with camel-tooling-model).
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getName <em>Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getKind <em>Kind</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getTitle <em>Title</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getDescription <em>Description</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getJavaType <em>Java Type</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSyntax <em>Syntax</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getAlternativeSyntax <em>Alternative Syntax</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getExtendsScheme <em>Extends Scheme</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getFirstVersion <em>First Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getLabels <em>Labels</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSupportLevel <em>Support Level</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isDeprecated <em>Deprecated</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isConsumerOnly <em>Consumer Only</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isProducerOnly <em>Producer Only</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isRemote <em>Remote</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isLenientProperties <em>Lenient Properties</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isAsync <em>Async</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getMetadataPath <em>Metadata Path</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getArtifact <em>Artifact</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getCapability <em>Capability</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getOptions <em>Options</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getHeaders <em>Headers</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getTemplates <em>Templates</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin()
 * @model
 * @generated
 */
@ProviderType
public interface ComponentTwin extends EObject {
	/**
	 * Returns the value of the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Scheme of a component ('kafka'), name of a language ('simple', 'ocl') or data format
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Name</em>' attribute.
	 * @see #setName(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Name()
	 * @model required="true"
	 * @generated
	 */
	String getName();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getName <em>Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Name</em>' attribute.
	 * @see #getName()
	 * @generated
	 */
	void setName(String value);

	/**
	 * Returns the value of the '<em><b>Kind</b></em>' attribute.
	 * The literals are from the enumeration {@link org.eclipse.fennec.camel.catalog.ComponentKind}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Kind</em>' attribute.
	 * @see org.eclipse.fennec.camel.catalog.ComponentKind
	 * @see #isSetKind()
	 * @see #unsetKind()
	 * @see #setKind(ComponentKind)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Kind()
	 * @model unsettable="true" required="true"
	 * @generated
	 */
	ComponentKind getKind();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getKind <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Kind</em>' attribute.
	 * @see org.eclipse.fennec.camel.catalog.ComponentKind
	 * @see #isSetKind()
	 * @see #unsetKind()
	 * @see #getKind()
	 * @generated
	 */
	void setKind(ComponentKind value);

	/**
	 * Unsets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getKind <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isSetKind()
	 * @see #getKind()
	 * @see #setKind(ComponentKind)
	 * @generated
	 */
	void unsetKind();

	/**
	 * Returns whether the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getKind <em>Kind</em>}' attribute is set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return whether the value of the '<em>Kind</em>' attribute is set.
	 * @see #unsetKind()
	 * @see #getKind()
	 * @see #setKind(ComponentKind)
	 * @generated
	 */
	boolean isSetKind();

	/**
	 * Returns the value of the '<em><b>Title</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Title</em>' attribute.
	 * @see #setTitle(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Title()
	 * @model
	 * @generated
	 */
	String getTitle();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getTitle <em>Title</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Title</em>' attribute.
	 * @see #getTitle()
	 * @generated
	 */
	void setTitle(String value);

	/**
	 * Returns the value of the '<em><b>Description</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Description</em>' attribute.
	 * @see #setDescription(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Description()
	 * @model
	 * @generated
	 */
	String getDescription();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getDescription <em>Description</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Description</em>' attribute.
	 * @see #getDescription()
	 * @generated
	 */
	void setDescription(String value);

	/**
	 * Returns the value of the '<em><b>Java Type</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Fully qualified class of the implementation
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Java Type</em>' attribute.
	 * @see #setJavaType(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_JavaType()
	 * @model
	 * @generated
	 */
	String getJavaType();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getJavaType <em>Java Type</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Java Type</em>' attribute.
	 * @see #getJavaType()
	 * @generated
	 */
	void setJavaType(String value);

	/**
	 * Returns the value of the '<em><b>Syntax</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * URI syntax of a component, e.g. 'kafka:topic'
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Syntax</em>' attribute.
	 * @see #setSyntax(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Syntax()
	 * @model
	 * @generated
	 */
	String getSyntax();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSyntax <em>Syntax</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Syntax</em>' attribute.
	 * @see #getSyntax()
	 * @generated
	 */
	void setSyntax(String value);

	/**
	 * Returns the value of the '<em><b>Alternative Syntax</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Alternative Syntax</em>' attribute.
	 * @see #setAlternativeSyntax(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_AlternativeSyntax()
	 * @model
	 * @generated
	 */
	String getAlternativeSyntax();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getAlternativeSyntax <em>Alternative Syntax</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Alternative Syntax</em>' attribute.
	 * @see #getAlternativeSyntax()
	 * @generated
	 */
	void setAlternativeSyntax(String value);

	/**
	 * Returns the value of the '<em><b>Extends Scheme</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Extends Scheme</em>' attribute.
	 * @see #setExtendsScheme(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_ExtendsScheme()
	 * @model
	 * @generated
	 */
	String getExtendsScheme();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getExtendsScheme <em>Extends Scheme</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Extends Scheme</em>' attribute.
	 * @see #getExtendsScheme()
	 * @generated
	 */
	void setExtendsScheme(String value);

	/**
	 * Returns the value of the '<em><b>First Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>First Version</em>' attribute.
	 * @see #setFirstVersion(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_FirstVersion()
	 * @model
	 * @generated
	 */
	String getFirstVersion();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getFirstVersion <em>First Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>First Version</em>' attribute.
	 * @see #getFirstVersion()
	 * @generated
	 */
	void setFirstVersion(String value);

	/**
	 * Returns the value of the '<em><b>Labels</b></em>' attribute list.
	 * The list contents are of type {@link java.lang.String}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Category labels, e.g. 'messaging'
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Labels</em>' attribute list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Labels()
	 * @model
	 * @generated
	 */
	EList<String> getLabels();

	/**
	 * Returns the value of the '<em><b>Support Level</b></em>' attribute.
	 * The literals are from the enumeration {@link org.eclipse.fennec.camel.catalog.SupportLevel}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Support Level</em>' attribute.
	 * @see org.eclipse.fennec.camel.catalog.SupportLevel
	 * @see #isSetSupportLevel()
	 * @see #unsetSupportLevel()
	 * @see #setSupportLevel(SupportLevel)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_SupportLevel()
	 * @model unsettable="true"
	 * @generated
	 */
	SupportLevel getSupportLevel();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSupportLevel <em>Support Level</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Support Level</em>' attribute.
	 * @see org.eclipse.fennec.camel.catalog.SupportLevel
	 * @see #isSetSupportLevel()
	 * @see #unsetSupportLevel()
	 * @see #getSupportLevel()
	 * @generated
	 */
	void setSupportLevel(SupportLevel value);

	/**
	 * Unsets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSupportLevel <em>Support Level</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isSetSupportLevel()
	 * @see #getSupportLevel()
	 * @see #setSupportLevel(SupportLevel)
	 * @generated
	 */
	void unsetSupportLevel();

	/**
	 * Returns whether the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSupportLevel <em>Support Level</em>}' attribute is set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return whether the value of the '<em>Support Level</em>' attribute is set.
	 * @see #unsetSupportLevel()
	 * @see #getSupportLevel()
	 * @see #setSupportLevel(SupportLevel)
	 * @generated
	 */
	boolean isSetSupportLevel();

	/**
	 * Returns the value of the '<em><b>Deprecated</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Deprecated</em>' attribute.
	 * @see #setDeprecated(boolean)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Deprecated()
	 * @model
	 * @generated
	 */
	boolean isDeprecated();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isDeprecated <em>Deprecated</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Deprecated</em>' attribute.
	 * @see #isDeprecated()
	 * @generated
	 */
	void setDeprecated(boolean value);

	/**
	 * Returns the value of the '<em><b>Consumer Only</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Consumer Only</em>' attribute.
	 * @see #setConsumerOnly(boolean)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_ConsumerOnly()
	 * @model
	 * @generated
	 */
	boolean isConsumerOnly();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isConsumerOnly <em>Consumer Only</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Consumer Only</em>' attribute.
	 * @see #isConsumerOnly()
	 * @generated
	 */
	void setConsumerOnly(boolean value);

	/**
	 * Returns the value of the '<em><b>Producer Only</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Producer Only</em>' attribute.
	 * @see #setProducerOnly(boolean)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_ProducerOnly()
	 * @model
	 * @generated
	 */
	boolean isProducerOnly();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isProducerOnly <em>Producer Only</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Producer Only</em>' attribute.
	 * @see #isProducerOnly()
	 * @generated
	 */
	void setProducerOnly(boolean value);

	/**
	 * Returns the value of the '<em><b>Remote</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Talks to a remote system (relevant for network isolation)
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Remote</em>' attribute.
	 * @see #setRemote(boolean)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Remote()
	 * @model
	 * @generated
	 */
	boolean isRemote();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isRemote <em>Remote</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Remote</em>' attribute.
	 * @see #isRemote()
	 * @generated
	 */
	void setRemote(boolean value);

	/**
	 * Returns the value of the '<em><b>Lenient Properties</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Lenient Properties</em>' attribute.
	 * @see #setLenientProperties(boolean)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_LenientProperties()
	 * @model
	 * @generated
	 */
	boolean isLenientProperties();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isLenientProperties <em>Lenient Properties</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Lenient Properties</em>' attribute.
	 * @see #isLenientProperties()
	 * @generated
	 */
	void setLenientProperties(boolean value);

	/**
	 * Returns the value of the '<em><b>Async</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Async</em>' attribute.
	 * @see #setAsync(boolean)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Async()
	 * @model
	 * @generated
	 */
	boolean isAsync();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isAsync <em>Async</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Async</em>' attribute.
	 * @see #isAsync()
	 * @generated
	 */
	void setAsync(boolean value);

	/**
	 * Returns the value of the '<em><b>Metadata Path</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Path of the JSON descriptor in the artifact
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Metadata Path</em>' attribute.
	 * @see #setMetadataPath(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_MetadataPath()
	 * @model
	 * @generated
	 */
	String getMetadataPath();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getMetadataPath <em>Metadata Path</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Metadata Path</em>' attribute.
	 * @see #getMetadataPath()
	 * @generated
	 */
	void setMetadataPath(String value);

	/**
	 * Returns the value of the '<em><b>Artifact</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Artifact that contains the component
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Artifact</em>' reference.
	 * @see #setArtifact(Artifact)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Artifact()
	 * @model required="true"
	 * @generated
	 */
	Artifact getArtifact();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getArtifact <em>Artifact</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Artifact</em>' reference.
	 * @see #getArtifact()
	 * @generated
	 */
	void setArtifact(Artifact value);

	/**
	 * Returns the value of the '<em><b>Capability</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Functional capability that exists only in the model, e.g. camel.component;scheme=kafka, camel.language;name=ocl, camel.dataformat;name=json-jackson. Used by the external resolver only.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Capability</em>' containment reference.
	 * @see #setCapability(Capability)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Capability()
	 * @model containment="true" required="true"
	 * @generated
	 */
	Capability getCapability();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getCapability <em>Capability</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Capability</em>' containment reference.
	 * @see #getCapability()
	 * @generated
	 */
	void setCapability(Capability value);

	/**
	 * Returns the value of the '<em><b>Options</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Option}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Component properties, path and query parameters
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Options</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Options()
	 * @model containment="true"
	 * @generated
	 */
	EList<Option> getOptions();

	/**
	 * Returns the value of the '<em><b>Headers</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Header}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Message headers the component reads or writes
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Headers</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Headers()
	 * @model containment="true"
	 * @generated
	 */
	EList<Header> getHeaders();

	/**
	 * Returns the value of the '<em><b>Templates</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.RuntimeTemplate}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Configurations the runtime needs for this component, one template per backend (e.g. emf-repo on H2), curated with the adapter of the backend. A flow selects one with the endpoint parameter backend; the resolver adds it to the feature.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Templates</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getComponentTwin_Templates()
	 * @model containment="true"
	 * @generated
	 */
	EList<RuntimeTemplate> getTemplates();

} // ComponentTwin
