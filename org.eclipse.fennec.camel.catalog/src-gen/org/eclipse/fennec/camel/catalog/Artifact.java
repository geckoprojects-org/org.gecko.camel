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
 * A representation of the model object '<em><b>Artifact</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * Twin of a jar: its Maven coordinates, digest and location, and the capabilities and requirements of its manifest, 1:1 as the jar declares them (exactly what the framework will see; otherwise a resolve result does not run). Maps onto org.osgi.resource.Resource.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getGroupId <em>Group Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getArtifactId <em>Artifact Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getVersion <em>Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getClassifier <em>Classifier</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getType <em>Type</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getDigest <em>Digest</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getDigestAlgorithm <em>Digest Algorithm</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getRepository <em>Repository</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getLocation <em>Location</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getBsn <em>Bsn</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getBundleVersion <em>Bundle Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getOrigin <em>Origin</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getWrap <em>Wrap</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getCapabilities <em>Capabilities</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getRequirements <em>Requirements</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.Artifact#getCompanions <em>Companions</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact()
 * @model
 * @generated
 */
@ProviderType
public interface Artifact extends EObject {
	/**
	 * Returns the value of the '<em><b>Group Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Group Id</em>' attribute.
	 * @see #setGroupId(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_GroupId()
	 * @model required="true"
	 * @generated
	 */
	String getGroupId();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getGroupId <em>Group Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Group Id</em>' attribute.
	 * @see #getGroupId()
	 * @generated
	 */
	void setGroupId(String value);

	/**
	 * Returns the value of the '<em><b>Artifact Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Artifact Id</em>' attribute.
	 * @see #setArtifactId(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_ArtifactId()
	 * @model required="true"
	 * @generated
	 */
	String getArtifactId();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getArtifactId <em>Artifact Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Artifact Id</em>' attribute.
	 * @see #getArtifactId()
	 * @generated
	 */
	void setArtifactId(String value);

	/**
	 * Returns the value of the '<em><b>Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Maven version
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Version</em>' attribute.
	 * @see #setVersion(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Version()
	 * @model required="true"
	 * @generated
	 */
	String getVersion();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getVersion <em>Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Version</em>' attribute.
	 * @see #getVersion()
	 * @generated
	 */
	void setVersion(String value);

	/**
	 * Returns the value of the '<em><b>Classifier</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Maven classifier, empty for the main jar
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Classifier</em>' attribute.
	 * @see #setClassifier(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Classifier()
	 * @model
	 * @generated
	 */
	String getClassifier();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getClassifier <em>Classifier</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Classifier</em>' attribute.
	 * @see #getClassifier()
	 * @generated
	 */
	void setClassifier(String value);

	/**
	 * Returns the value of the '<em><b>Type</b></em>' attribute.
	 * The default value is <code>"jar"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Maven type
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Type</em>' attribute.
	 * @see #setType(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Type()
	 * @model default="jar"
	 * @generated
	 */
	String getType();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getType <em>Type</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Type</em>' attribute.
	 * @see #getType()
	 * @generated
	 */
	void setType(String value);

	/**
	 * Returns the value of the '<em><b>Digest</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Hex digest of the jar as it is installed (for a wrapped artifact: of the wrapped jar)
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Digest</em>' attribute.
	 * @see #setDigest(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Digest()
	 * @model required="true"
	 * @generated
	 */
	String getDigest();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getDigest <em>Digest</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Digest</em>' attribute.
	 * @see #getDigest()
	 * @generated
	 */
	void setDigest(String value);

	/**
	 * Returns the value of the '<em><b>Digest Algorithm</b></em>' attribute.
	 * The default value is <code>"SHA-256"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Digest Algorithm</em>' attribute.
	 * @see #setDigestAlgorithm(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_DigestAlgorithm()
	 * @model default="SHA-256"
	 * @generated
	 */
	String getDigestAlgorithm();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getDigestAlgorithm <em>Digest Algorithm</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Digest Algorithm</em>' attribute.
	 * @see #getDigestAlgorithm()
	 * @generated
	 */
	void setDigestAlgorithm(String value);

	/**
	 * Returns the value of the '<em><b>Repository</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Repository of the original artifact
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Repository</em>' reference.
	 * @see #setRepository(Repository)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Repository()
	 * @model
	 * @generated
	 */
	Repository getRepository();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getRepository <em>Repository</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Repository</em>' reference.
	 * @see #getRepository()
	 * @generated
	 */
	void setRepository(Repository value);

	/**
	 * Returns the value of the '<em><b>Location</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * URL or repository path of the jar as it is installed; for a wrapped artifact the location of the wrapped jar
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Location</em>' attribute.
	 * @see #setLocation(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Location()
	 * @model
	 * @generated
	 */
	String getLocation();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getLocation <em>Location</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Location</em>' attribute.
	 * @see #getLocation()
	 * @generated
	 */
	void setLocation(String value);

	/**
	 * Returns the value of the '<em><b>Bsn</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Bundle-SymbolicName
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Bsn</em>' attribute.
	 * @see #setBsn(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Bsn()
	 * @model required="true"
	 * @generated
	 */
	String getBsn();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getBsn <em>Bsn</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Bsn</em>' attribute.
	 * @see #getBsn()
	 * @generated
	 */
	void setBsn(String value);

	/**
	 * Returns the value of the '<em><b>Bundle Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Bundle-Version
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Bundle Version</em>' attribute.
	 * @see #setBundleVersion(String)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_BundleVersion()
	 * @model required="true"
	 * @generated
	 */
	String getBundleVersion();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getBundleVersion <em>Bundle Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Bundle Version</em>' attribute.
	 * @see #getBundleVersion()
	 * @generated
	 */
	void setBundleVersion(String value);

	/**
	 * Returns the value of the '<em><b>Origin</b></em>' attribute.
	 * The literals are from the enumeration {@link org.eclipse.fennec.camel.catalog.ArtifactOrigin}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Whether the jar is a bundle by itself, was wrapped, or belongs to a target platform
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Origin</em>' attribute.
	 * @see org.eclipse.fennec.camel.catalog.ArtifactOrigin
	 * @see #isSetOrigin()
	 * @see #unsetOrigin()
	 * @see #setOrigin(ArtifactOrigin)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Origin()
	 * @model unsettable="true"
	 * @generated
	 */
	ArtifactOrigin getOrigin();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getOrigin <em>Origin</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Origin</em>' attribute.
	 * @see org.eclipse.fennec.camel.catalog.ArtifactOrigin
	 * @see #isSetOrigin()
	 * @see #unsetOrigin()
	 * @see #getOrigin()
	 * @generated
	 */
	void setOrigin(ArtifactOrigin value);

	/**
	 * Unsets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getOrigin <em>Origin</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isSetOrigin()
	 * @see #getOrigin()
	 * @see #setOrigin(ArtifactOrigin)
	 * @generated
	 */
	void unsetOrigin();

	/**
	 * Returns whether the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getOrigin <em>Origin</em>}' attribute is set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return whether the value of the '<em>Origin</em>' attribute is set.
	 * @see #unsetOrigin()
	 * @see #getOrigin()
	 * @see #setOrigin(ArtifactOrigin)
	 * @generated
	 */
	boolean isSetOrigin();

	/**
	 * Returns the value of the '<em><b>Wrap</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * How a plain jar was turned into a bundle; empty for real bundles
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Wrap</em>' containment reference.
	 * @see #setWrap(WrapInstruction)
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Wrap()
	 * @model containment="true"
	 * @generated
	 */
	WrapInstruction getWrap();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.camel.catalog.Artifact#getWrap <em>Wrap</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Wrap</em>' containment reference.
	 * @see #getWrap()
	 * @generated
	 */
	void setWrap(WrapInstruction value);

	/**
	 * Returns the value of the '<em><b>Capabilities</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Capability}.
	 * It is bidirectional and its opposite is '{@link org.eclipse.fennec.camel.catalog.Capability#getResource <em>Resource</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Capabilities of the manifest (osgi.identity, osgi.wiring.package, osgi.service, osgi.serviceloader ...)
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Capabilities</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Capabilities()
	 * @see org.eclipse.fennec.camel.catalog.Capability#getResource
	 * @model opposite="resource" containment="true"
	 * @generated
	 */
	EList<Capability> getCapabilities();

	/**
	 * Returns the value of the '<em><b>Requirements</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Requirement}.
	 * It is bidirectional and its opposite is '{@link org.eclipse.fennec.camel.catalog.Requirement#getResource <em>Resource</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Requirements of the manifest (osgi.wiring.package, osgi.ee, osgi.extender ...)
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Requirements</em>' containment reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Requirements()
	 * @see org.eclipse.fennec.camel.catalog.Requirement#getResource
	 * @model opposite="resource" containment="true"
	 * @generated
	 */
	EList<Requirement> getRequirements();

	/**
	 * Returns the value of the '<em><b>Companions</b></em>' reference list.
	 * The list contents are of type {@link org.eclipse.fennec.camel.catalog.Artifact}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Bundles the adapter of this component bundle brings beyond the base: the resolved -runbundles of its adapter.bndrun minus those of the target platform (the closure resolve.adapter proved, optional dependencies shipped deliberately included). The resolver treats them as mandatory requirements of this artifact. Set on the component bundles an adapter requires by identity.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Companions</em>' reference list.
	 * @see org.eclipse.fennec.camel.catalog.CatalogPackage#getArtifact_Companions()
	 * @model
	 * @generated
	 */
	EList<Artifact> getCompanions();

} // Artifact
