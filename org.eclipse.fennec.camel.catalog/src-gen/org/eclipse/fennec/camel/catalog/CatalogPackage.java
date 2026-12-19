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


import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EReference;

import org.eclipse.fennec.emf.osgi.annotation.provide.EPackage;

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * The <b>Package</b> for the model.
 * It contains accessors for the meta objects to represent
 * <ul>
 *   <li>each class,</li>
 *   <li>each feature of each class,</li>
 *   <li>each operation of each class,</li>
 *   <li>each enum,</li>
 *   <li>and each data type</li>
 * </ul>
 * <!-- end-user-doc -->
 * <!-- begin-model-doc -->
 * Digital twin of the Camel components of a repository: the artifacts with the capabilities and requirements of their manifests, the component descriptions with their options, the target platforms of the executors and, optionally, cached hulls. Input of the external resolver; the manifests and the repository itself are never changed.
 * <!-- end-model-doc -->
 * @see org.eclipse.fennec.camel.catalog.CatalogFactory
 * @model kind="package"
 * @generated
 */
@ProviderType
@EPackage(uri = CatalogPackage.eNS_URI, fingerprint = "fp1:1122e39e8216c7c49ebd2939e1bdc3eb58e10952cef0f33948c3bb1bd20e184b", genModel = "/model/camel-catalog.genmodel", genModelSourceLocations = {"model/camel-catalog.genmodel","org.eclipse.fennec.camel.catalog/model/camel-catalog.genmodel"}, ecore = "/model/camel-catalog.ecore", ecoreSourceLocations = "/model/camel-catalog.ecore")
public interface CatalogPackage extends org.eclipse.emf.ecore.EPackage {
	/**
	 * The package name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNAME = "catalog";

	/**
	 * The package namespace URI.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_URI = "http://fennec.eclipse.org/camel/catalog/1.0";

	/**
	 * The package namespace name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_PREFIX = "catalog";

	/**
	 * The singleton instance of the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	CatalogPackage eINSTANCE = org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl.init();

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl <em>Catalog</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getCatalog()
	 * @generated
	 */
	int CATALOG = 0;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__NAME = 0;

	/**
	 * The feature id for the '<em><b>Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__VERSION = 1;

	/**
	 * The feature id for the '<em><b>Camel Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__CAMEL_VERSION = 2;

	/**
	 * The feature id for the '<em><b>Generated At</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__GENERATED_AT = 3;

	/**
	 * The feature id for the '<em><b>Generator</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__GENERATOR = 4;

	/**
	 * The feature id for the '<em><b>Repositories</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__REPOSITORIES = 5;

	/**
	 * The feature id for the '<em><b>Artifacts</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__ARTIFACTS = 6;

	/**
	 * The feature id for the '<em><b>Components</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__COMPONENTS = 7;

	/**
	 * The feature id for the '<em><b>Platforms</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__PLATFORMS = 8;

	/**
	 * The feature id for the '<em><b>Hulls</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG__HULLS = 9;

	/**
	 * The number of structural features of the '<em>Catalog</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG_FEATURE_COUNT = 10;

	/**
	 * The number of operations of the '<em>Catalog</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CATALOG_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.RepositoryImpl <em>Repository</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.RepositoryImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getRepository()
	 * @generated
	 */
	int REPOSITORY = 1;

	/**
	 * The feature id for the '<em><b>Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REPOSITORY__ID = 0;

	/**
	 * The feature id for the '<em><b>Url</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REPOSITORY__URL = 1;

	/**
	 * The number of structural features of the '<em>Repository</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REPOSITORY_FEATURE_COUNT = 2;

	/**
	 * The number of operations of the '<em>Repository</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REPOSITORY_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl <em>Artifact</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.ArtifactImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getArtifact()
	 * @generated
	 */
	int ARTIFACT = 2;

	/**
	 * The feature id for the '<em><b>Group Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__GROUP_ID = 0;

	/**
	 * The feature id for the '<em><b>Artifact Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__ARTIFACT_ID = 1;

	/**
	 * The feature id for the '<em><b>Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__VERSION = 2;

	/**
	 * The feature id for the '<em><b>Classifier</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__CLASSIFIER = 3;

	/**
	 * The feature id for the '<em><b>Type</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__TYPE = 4;

	/**
	 * The feature id for the '<em><b>Digest</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__DIGEST = 5;

	/**
	 * The feature id for the '<em><b>Digest Algorithm</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__DIGEST_ALGORITHM = 6;

	/**
	 * The feature id for the '<em><b>Repository</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__REPOSITORY = 7;

	/**
	 * The feature id for the '<em><b>Location</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__LOCATION = 8;

	/**
	 * The feature id for the '<em><b>Bsn</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__BSN = 9;

	/**
	 * The feature id for the '<em><b>Bundle Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__BUNDLE_VERSION = 10;

	/**
	 * The feature id for the '<em><b>Origin</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__ORIGIN = 11;

	/**
	 * The feature id for the '<em><b>Wrap</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__WRAP = 12;

	/**
	 * The feature id for the '<em><b>Capabilities</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__CAPABILITIES = 13;

	/**
	 * The feature id for the '<em><b>Requirements</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__REQUIREMENTS = 14;

	/**
	 * The feature id for the '<em><b>Companions</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT__COMPANIONS = 15;

	/**
	 * The number of structural features of the '<em>Artifact</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT_FEATURE_COUNT = 16;

	/**
	 * The number of operations of the '<em>Artifact</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ARTIFACT_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.WrapInstructionImpl <em>Wrap Instruction</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.WrapInstructionImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getWrapInstruction()
	 * @generated
	 */
	int WRAP_INSTRUCTION = 3;

	/**
	 * The feature id for the '<em><b>Source</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int WRAP_INSTRUCTION__SOURCE = 0;

	/**
	 * The feature id for the '<em><b>Instructions</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int WRAP_INSTRUCTION__INSTRUCTIONS = 1;

	/**
	 * The feature id for the '<em><b>Original Digest</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int WRAP_INSTRUCTION__ORIGINAL_DIGEST = 2;

	/**
	 * The number of structural features of the '<em>Wrap Instruction</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int WRAP_INSTRUCTION_FEATURE_COUNT = 3;

	/**
	 * The number of operations of the '<em>Wrap Instruction</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int WRAP_INSTRUCTION_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.EntryImpl <em>Entry</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.EntryImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getEntry()
	 * @generated
	 */
	int ENTRY = 4;

	/**
	 * The feature id for the '<em><b>Key</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENTRY__KEY = 0;

	/**
	 * The feature id for the '<em><b>Value</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENTRY__VALUE = 1;

	/**
	 * The number of structural features of the '<em>Entry</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENTRY_FEATURE_COUNT = 2;

	/**
	 * The number of operations of the '<em>Entry</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ENTRY_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.NamespacedImpl <em>Namespaced</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.NamespacedImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getNamespaced()
	 * @generated
	 */
	int NAMESPACED = 5;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int NAMESPACED__NAMESPACE = 0;

	/**
	 * The feature id for the '<em><b>Attributes</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int NAMESPACED__ATTRIBUTES = 1;

	/**
	 * The feature id for the '<em><b>Directives</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int NAMESPACED__DIRECTIVES = 2;

	/**
	 * The number of structural features of the '<em>Namespaced</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int NAMESPACED_FEATURE_COUNT = 3;

	/**
	 * The number of operations of the '<em>Namespaced</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int NAMESPACED_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.CapabilityImpl <em>Capability</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.CapabilityImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getCapability()
	 * @generated
	 */
	int CAPABILITY = 6;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CAPABILITY__NAMESPACE = NAMESPACED__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Attributes</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CAPABILITY__ATTRIBUTES = NAMESPACED__ATTRIBUTES;

	/**
	 * The feature id for the '<em><b>Directives</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CAPABILITY__DIRECTIVES = NAMESPACED__DIRECTIVES;

	/**
	 * The feature id for the '<em><b>Resource</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CAPABILITY__RESOURCE = NAMESPACED_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Capability</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CAPABILITY_FEATURE_COUNT = NAMESPACED_FEATURE_COUNT + 1;

	/**
	 * The number of operations of the '<em>Capability</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int CAPABILITY_OPERATION_COUNT = NAMESPACED_OPERATION_COUNT + 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.RequirementImpl <em>Requirement</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.RequirementImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getRequirement()
	 * @generated
	 */
	int REQUIREMENT = 7;

	/**
	 * The feature id for the '<em><b>Namespace</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REQUIREMENT__NAMESPACE = NAMESPACED__NAMESPACE;

	/**
	 * The feature id for the '<em><b>Attributes</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REQUIREMENT__ATTRIBUTES = NAMESPACED__ATTRIBUTES;

	/**
	 * The feature id for the '<em><b>Directives</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REQUIREMENT__DIRECTIVES = NAMESPACED__DIRECTIVES;

	/**
	 * The feature id for the '<em><b>Resource</b></em>' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REQUIREMENT__RESOURCE = NAMESPACED_FEATURE_COUNT + 0;

	/**
	 * The number of structural features of the '<em>Requirement</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REQUIREMENT_FEATURE_COUNT = NAMESPACED_FEATURE_COUNT + 1;

	/**
	 * The number of operations of the '<em>Requirement</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int REQUIREMENT_OPERATION_COUNT = NAMESPACED_OPERATION_COUNT + 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.AttributeImpl <em>Attribute</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.AttributeImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getAttribute()
	 * @generated
	 */
	int ATTRIBUTE = 8;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATTRIBUTE__NAME = 0;

	/**
	 * The feature id for the '<em><b>Type</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATTRIBUTE__TYPE = 1;

	/**
	 * The feature id for the '<em><b>Value</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATTRIBUTE__VALUE = 2;

	/**
	 * The feature id for the '<em><b>Values</b></em>' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATTRIBUTE__VALUES = 3;

	/**
	 * The number of structural features of the '<em>Attribute</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATTRIBUTE_FEATURE_COUNT = 4;

	/**
	 * The number of operations of the '<em>Attribute</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int ATTRIBUTE_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.DirectiveImpl <em>Directive</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.DirectiveImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getDirective()
	 * @generated
	 */
	int DIRECTIVE = 9;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIRECTIVE__NAME = 0;

	/**
	 * The feature id for the '<em><b>Value</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIRECTIVE__VALUE = 1;

	/**
	 * The number of structural features of the '<em>Directive</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIRECTIVE_FEATURE_COUNT = 2;

	/**
	 * The number of operations of the '<em>Directive</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DIRECTIVE_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl <em>Component Twin</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getComponentTwin()
	 * @generated
	 */
	int COMPONENT_TWIN = 10;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__NAME = 0;

	/**
	 * The feature id for the '<em><b>Kind</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__KIND = 1;

	/**
	 * The feature id for the '<em><b>Title</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__TITLE = 2;

	/**
	 * The feature id for the '<em><b>Description</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__DESCRIPTION = 3;

	/**
	 * The feature id for the '<em><b>Java Type</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__JAVA_TYPE = 4;

	/**
	 * The feature id for the '<em><b>Syntax</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__SYNTAX = 5;

	/**
	 * The feature id for the '<em><b>Alternative Syntax</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__ALTERNATIVE_SYNTAX = 6;

	/**
	 * The feature id for the '<em><b>Extends Scheme</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__EXTENDS_SCHEME = 7;

	/**
	 * The feature id for the '<em><b>First Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__FIRST_VERSION = 8;

	/**
	 * The feature id for the '<em><b>Labels</b></em>' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__LABELS = 9;

	/**
	 * The feature id for the '<em><b>Support Level</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__SUPPORT_LEVEL = 10;

	/**
	 * The feature id for the '<em><b>Deprecated</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__DEPRECATED = 11;

	/**
	 * The feature id for the '<em><b>Consumer Only</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__CONSUMER_ONLY = 12;

	/**
	 * The feature id for the '<em><b>Producer Only</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__PRODUCER_ONLY = 13;

	/**
	 * The feature id for the '<em><b>Remote</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__REMOTE = 14;

	/**
	 * The feature id for the '<em><b>Lenient Properties</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__LENIENT_PROPERTIES = 15;

	/**
	 * The feature id for the '<em><b>Async</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__ASYNC = 16;

	/**
	 * The feature id for the '<em><b>Metadata Path</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__METADATA_PATH = 17;

	/**
	 * The feature id for the '<em><b>Artifact</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__ARTIFACT = 18;

	/**
	 * The feature id for the '<em><b>Capability</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__CAPABILITY = 19;

	/**
	 * The feature id for the '<em><b>Options</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__OPTIONS = 20;

	/**
	 * The feature id for the '<em><b>Headers</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__HEADERS = 21;

	/**
	 * The feature id for the '<em><b>Templates</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN__TEMPLATES = 22;

	/**
	 * The number of structural features of the '<em>Component Twin</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN_FEATURE_COUNT = 23;

	/**
	 * The number of operations of the '<em>Component Twin</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_TWIN_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.OptionImpl <em>Option</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.OptionImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getOption()
	 * @generated
	 */
	int OPTION = 11;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__NAME = 0;

	/**
	 * The feature id for the '<em><b>Kind</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__KIND = 1;

	/**
	 * The feature id for the '<em><b>Display Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__DISPLAY_NAME = 2;

	/**
	 * The feature id for the '<em><b>Description</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__DESCRIPTION = 3;

	/**
	 * The feature id for the '<em><b>Type</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__TYPE = 4;

	/**
	 * The feature id for the '<em><b>Java Type</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__JAVA_TYPE = 5;

	/**
	 * The feature id for the '<em><b>Required</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__REQUIRED = 6;

	/**
	 * The feature id for the '<em><b>Default Value</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__DEFAULT_VALUE = 7;

	/**
	 * The feature id for the '<em><b>Enum Values</b></em>' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__ENUM_VALUES = 8;

	/**
	 * The feature id for the '<em><b>Secret</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__SECRET = 9;

	/**
	 * The feature id for the '<em><b>Group</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__GROUP = 10;

	/**
	 * The feature id for the '<em><b>Labels</b></em>' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__LABELS = 11;

	/**
	 * The feature id for the '<em><b>Deprecated</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__DEPRECATED = 12;

	/**
	 * The feature id for the '<em><b>Multi Value</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__MULTI_VALUE = 13;

	/**
	 * The feature id for the '<em><b>Prefix</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__PREFIX = 14;

	/**
	 * The feature id for the '<em><b>Autowired</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION__AUTOWIRED = 15;

	/**
	 * The number of structural features of the '<em>Option</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION_FEATURE_COUNT = 16;

	/**
	 * The number of operations of the '<em>Option</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int OPTION_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.HeaderImpl <em>Header</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.HeaderImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getHeader()
	 * @generated
	 */
	int HEADER = 12;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER__NAME = 0;

	/**
	 * The feature id for the '<em><b>Java Type</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER__JAVA_TYPE = 1;

	/**
	 * The feature id for the '<em><b>Description</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER__DESCRIPTION = 2;

	/**
	 * The feature id for the '<em><b>Group</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER__GROUP = 3;

	/**
	 * The feature id for the '<em><b>Constant Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER__CONSTANT_NAME = 4;

	/**
	 * The feature id for the '<em><b>Deprecated</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER__DEPRECATED = 5;

	/**
	 * The number of structural features of the '<em>Header</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER_FEATURE_COUNT = 6;

	/**
	 * The number of operations of the '<em>Header</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int HEADER_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl <em>Target Platform</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getTargetPlatform()
	 * @generated
	 */
	int TARGET_PLATFORM = 13;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TARGET_PLATFORM__NAME = 0;

	/**
	 * The feature id for the '<em><b>Framework</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TARGET_PLATFORM__FRAMEWORK = 1;

	/**
	 * The feature id for the '<em><b>Execution Environment</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TARGET_PLATFORM__EXECUTION_ENVIRONMENT = 2;

	/**
	 * The feature id for the '<em><b>System Capabilities</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TARGET_PLATFORM__SYSTEM_CAPABILITIES = 3;

	/**
	 * The feature id for the '<em><b>Base Feature</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TARGET_PLATFORM__BASE_FEATURE = 4;

	/**
	 * The number of structural features of the '<em>Target Platform</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TARGET_PLATFORM_FEATURE_COUNT = 5;

	/**
	 * The number of operations of the '<em>Target Platform</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TARGET_PLATFORM_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.ComponentHullImpl <em>Component Hull</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.ComponentHullImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getComponentHull()
	 * @generated
	 */
	int COMPONENT_HULL = 14;

	/**
	 * The feature id for the '<em><b>Component</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_HULL__COMPONENT = 0;

	/**
	 * The feature id for the '<em><b>Platform</b></em>' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_HULL__PLATFORM = 1;

	/**
	 * The feature id for the '<em><b>Artifacts</b></em>' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_HULL__ARTIFACTS = 2;

	/**
	 * The feature id for the '<em><b>Resolved At</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_HULL__RESOLVED_AT = 3;

	/**
	 * The feature id for the '<em><b>Resolver</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_HULL__RESOLVER = 4;

	/**
	 * The number of structural features of the '<em>Component Hull</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_HULL_FEATURE_COUNT = 5;

	/**
	 * The number of operations of the '<em>Component Hull</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int COMPONENT_HULL_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.RuntimeTemplateImpl <em>Runtime Template</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.RuntimeTemplateImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getRuntimeTemplate()
	 * @generated
	 */
	int RUNTIME_TEMPLATE = 15;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RUNTIME_TEMPLATE__NAME = 0;

	/**
	 * The feature id for the '<em><b>Description</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RUNTIME_TEMPLATE__DESCRIPTION = 1;

	/**
	 * The feature id for the '<em><b>Adapter</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RUNTIME_TEMPLATE__ADAPTER = 2;

	/**
	 * The feature id for the '<em><b>Variables</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RUNTIME_TEMPLATE__VARIABLES = 3;

	/**
	 * The feature id for the '<em><b>Configurations</b></em>' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RUNTIME_TEMPLATE__CONFIGURATIONS = 4;

	/**
	 * The number of structural features of the '<em>Runtime Template</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RUNTIME_TEMPLATE_FEATURE_COUNT = 5;

	/**
	 * The number of operations of the '<em>Runtime Template</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int RUNTIME_TEMPLATE_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.TemplateVariableImpl <em>Template Variable</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.TemplateVariableImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getTemplateVariable()
	 * @generated
	 */
	int TEMPLATE_VARIABLE = 16;

	/**
	 * The feature id for the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_VARIABLE__NAME = 0;

	/**
	 * The feature id for the '<em><b>Description</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_VARIABLE__DESCRIPTION = 1;

	/**
	 * The feature id for the '<em><b>Secret</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_VARIABLE__SECRET = 2;

	/**
	 * The feature id for the '<em><b>Default Value</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_VARIABLE__DEFAULT_VALUE = 3;

	/**
	 * The number of structural features of the '<em>Template Variable</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_VARIABLE_FEATURE_COUNT = 4;

	/**
	 * The number of operations of the '<em>Template Variable</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_VARIABLE_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.impl.TemplateConfigurationImpl <em>Template Configuration</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.impl.TemplateConfigurationImpl
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getTemplateConfiguration()
	 * @generated
	 */
	int TEMPLATE_CONFIGURATION = 17;

	/**
	 * The feature id for the '<em><b>Pid</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_CONFIGURATION__PID = 0;

	/**
	 * The feature id for the '<em><b>Properties</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_CONFIGURATION__PROPERTIES = 1;

	/**
	 * The number of structural features of the '<em>Template Configuration</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_CONFIGURATION_FEATURE_COUNT = 2;

	/**
	 * The number of operations of the '<em>Template Configuration</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int TEMPLATE_CONFIGURATION_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.ArtifactOrigin <em>Artifact Origin</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.ArtifactOrigin
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getArtifactOrigin()
	 * @generated
	 */
	int ARTIFACT_ORIGIN = 18;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.AttributeType <em>Attribute Type</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.AttributeType
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getAttributeType()
	 * @generated
	 */
	int ATTRIBUTE_TYPE = 19;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.ComponentKind <em>Component Kind</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.ComponentKind
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getComponentKind()
	 * @generated
	 */
	int COMPONENT_KIND = 20;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.SupportLevel <em>Support Level</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.SupportLevel
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getSupportLevel()
	 * @generated
	 */
	int SUPPORT_LEVEL = 21;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.catalog.OptionKind <em>Option Kind</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.catalog.OptionKind
	 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getOptionKind()
	 * @generated
	 */
	int OPTION_KIND = 22;


	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Catalog <em>Catalog</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Catalog</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog
	 * @generated
	 */
	EClass getCatalog();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Catalog#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getName()
	 * @see #getCatalog()
	 * @generated
	 */
	EAttribute getCatalog_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Catalog#getVersion <em>Version</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Version</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getVersion()
	 * @see #getCatalog()
	 * @generated
	 */
	EAttribute getCatalog_Version();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Catalog#getCamelVersion <em>Camel Version</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Camel Version</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getCamelVersion()
	 * @see #getCatalog()
	 * @generated
	 */
	EAttribute getCatalog_CamelVersion();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Catalog#getGeneratedAt <em>Generated At</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Generated At</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getGeneratedAt()
	 * @see #getCatalog()
	 * @generated
	 */
	EAttribute getCatalog_GeneratedAt();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Catalog#getGenerator <em>Generator</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Generator</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getGenerator()
	 * @see #getCatalog()
	 * @generated
	 */
	EAttribute getCatalog_Generator();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Catalog#getRepositories <em>Repositories</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Repositories</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getRepositories()
	 * @see #getCatalog()
	 * @generated
	 */
	EReference getCatalog_Repositories();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Catalog#getArtifacts <em>Artifacts</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Artifacts</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getArtifacts()
	 * @see #getCatalog()
	 * @generated
	 */
	EReference getCatalog_Artifacts();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Catalog#getComponents <em>Components</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Components</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getComponents()
	 * @see #getCatalog()
	 * @generated
	 */
	EReference getCatalog_Components();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Catalog#getPlatforms <em>Platforms</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Platforms</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getPlatforms()
	 * @see #getCatalog()
	 * @generated
	 */
	EReference getCatalog_Platforms();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Catalog#getHulls <em>Hulls</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Hulls</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Catalog#getHulls()
	 * @see #getCatalog()
	 * @generated
	 */
	EReference getCatalog_Hulls();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Repository <em>Repository</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Repository</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Repository
	 * @generated
	 */
	EClass getRepository();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Repository#getId <em>Id</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Id</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Repository#getId()
	 * @see #getRepository()
	 * @generated
	 */
	EAttribute getRepository_Id();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Repository#getUrl <em>Url</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Url</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Repository#getUrl()
	 * @see #getRepository()
	 * @generated
	 */
	EAttribute getRepository_Url();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Artifact <em>Artifact</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Artifact</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact
	 * @generated
	 */
	EClass getArtifact();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getGroupId <em>Group Id</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Group Id</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getGroupId()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_GroupId();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getArtifactId <em>Artifact Id</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Artifact Id</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getArtifactId()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_ArtifactId();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getVersion <em>Version</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Version</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getVersion()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_Version();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getClassifier <em>Classifier</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Classifier</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getClassifier()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_Classifier();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getType <em>Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Type</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getType()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_Type();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getDigest <em>Digest</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Digest</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getDigest()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_Digest();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getDigestAlgorithm <em>Digest Algorithm</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Digest Algorithm</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getDigestAlgorithm()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_DigestAlgorithm();

	/**
	 * Returns the meta object for the reference '{@link org.eclipse.fennec.camel.catalog.Artifact#getRepository <em>Repository</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Repository</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getRepository()
	 * @see #getArtifact()
	 * @generated
	 */
	EReference getArtifact_Repository();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getLocation <em>Location</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Location</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getLocation()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_Location();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getBsn <em>Bsn</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Bsn</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getBsn()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_Bsn();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getBundleVersion <em>Bundle Version</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Bundle Version</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getBundleVersion()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_BundleVersion();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Artifact#getOrigin <em>Origin</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Origin</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getOrigin()
	 * @see #getArtifact()
	 * @generated
	 */
	EAttribute getArtifact_Origin();

	/**
	 * Returns the meta object for the containment reference '{@link org.eclipse.fennec.camel.catalog.Artifact#getWrap <em>Wrap</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference '<em>Wrap</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getWrap()
	 * @see #getArtifact()
	 * @generated
	 */
	EReference getArtifact_Wrap();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Artifact#getCapabilities <em>Capabilities</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Capabilities</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getCapabilities()
	 * @see #getArtifact()
	 * @generated
	 */
	EReference getArtifact_Capabilities();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Artifact#getRequirements <em>Requirements</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Requirements</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getRequirements()
	 * @see #getArtifact()
	 * @generated
	 */
	EReference getArtifact_Requirements();

	/**
	 * Returns the meta object for the reference list '{@link org.eclipse.fennec.camel.catalog.Artifact#getCompanions <em>Companions</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Companions</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Artifact#getCompanions()
	 * @see #getArtifact()
	 * @generated
	 */
	EReference getArtifact_Companions();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.WrapInstruction <em>Wrap Instruction</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Wrap Instruction</em>'.
	 * @see org.eclipse.fennec.camel.catalog.WrapInstruction
	 * @generated
	 */
	EClass getWrapInstruction();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getSource <em>Source</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Source</em>'.
	 * @see org.eclipse.fennec.camel.catalog.WrapInstruction#getSource()
	 * @see #getWrapInstruction()
	 * @generated
	 */
	EAttribute getWrapInstruction_Source();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getInstructions <em>Instructions</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Instructions</em>'.
	 * @see org.eclipse.fennec.camel.catalog.WrapInstruction#getInstructions()
	 * @see #getWrapInstruction()
	 * @generated
	 */
	EReference getWrapInstruction_Instructions();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.WrapInstruction#getOriginalDigest <em>Original Digest</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Original Digest</em>'.
	 * @see org.eclipse.fennec.camel.catalog.WrapInstruction#getOriginalDigest()
	 * @see #getWrapInstruction()
	 * @generated
	 */
	EAttribute getWrapInstruction_OriginalDigest();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Entry <em>Entry</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Entry</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Entry
	 * @generated
	 */
	EClass getEntry();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Entry#getKey <em>Key</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Key</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Entry#getKey()
	 * @see #getEntry()
	 * @generated
	 */
	EAttribute getEntry_Key();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Entry#getValue <em>Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Value</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Entry#getValue()
	 * @see #getEntry()
	 * @generated
	 */
	EAttribute getEntry_Value();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Namespaced <em>Namespaced</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Namespaced</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Namespaced
	 * @generated
	 */
	EClass getNamespaced();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Namespaced#getNamespace <em>Namespace</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Namespace</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Namespaced#getNamespace()
	 * @see #getNamespaced()
	 * @generated
	 */
	EAttribute getNamespaced_Namespace();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Namespaced#getAttributes <em>Attributes</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Attributes</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Namespaced#getAttributes()
	 * @see #getNamespaced()
	 * @generated
	 */
	EReference getNamespaced_Attributes();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.Namespaced#getDirectives <em>Directives</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Directives</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Namespaced#getDirectives()
	 * @see #getNamespaced()
	 * @generated
	 */
	EReference getNamespaced_Directives();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Capability <em>Capability</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Capability</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Capability
	 * @generated
	 */
	EClass getCapability();

	/**
	 * Returns the meta object for the container reference '{@link org.eclipse.fennec.camel.catalog.Capability#getResource <em>Resource</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the container reference '<em>Resource</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Capability#getResource()
	 * @see #getCapability()
	 * @generated
	 */
	EReference getCapability_Resource();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Requirement <em>Requirement</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Requirement</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Requirement
	 * @generated
	 */
	EClass getRequirement();

	/**
	 * Returns the meta object for the container reference '{@link org.eclipse.fennec.camel.catalog.Requirement#getResource <em>Resource</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the container reference '<em>Resource</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Requirement#getResource()
	 * @see #getRequirement()
	 * @generated
	 */
	EReference getRequirement_Resource();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Attribute <em>Attribute</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Attribute</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Attribute
	 * @generated
	 */
	EClass getAttribute();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Attribute#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Attribute#getName()
	 * @see #getAttribute()
	 * @generated
	 */
	EAttribute getAttribute_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Attribute#getType <em>Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Type</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Attribute#getType()
	 * @see #getAttribute()
	 * @generated
	 */
	EAttribute getAttribute_Type();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Attribute#getValue <em>Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Value</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Attribute#getValue()
	 * @see #getAttribute()
	 * @generated
	 */
	EAttribute getAttribute_Value();

	/**
	 * Returns the meta object for the attribute list '{@link org.eclipse.fennec.camel.catalog.Attribute#getValues <em>Values</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute list '<em>Values</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Attribute#getValues()
	 * @see #getAttribute()
	 * @generated
	 */
	EAttribute getAttribute_Values();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Directive <em>Directive</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Directive</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Directive
	 * @generated
	 */
	EClass getDirective();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Directive#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Directive#getName()
	 * @see #getDirective()
	 * @generated
	 */
	EAttribute getDirective_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Directive#getValue <em>Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Value</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Directive#getValue()
	 * @see #getDirective()
	 * @generated
	 */
	EAttribute getDirective_Value();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.ComponentTwin <em>Component Twin</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Component Twin</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin
	 * @generated
	 */
	EClass getComponentTwin();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getName()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getKind <em>Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Kind</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getKind()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Kind();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getTitle <em>Title</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Title</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getTitle()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Title();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getDescription <em>Description</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Description</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getDescription()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Description();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getJavaType <em>Java Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Java Type</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getJavaType()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_JavaType();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSyntax <em>Syntax</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Syntax</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getSyntax()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Syntax();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getAlternativeSyntax <em>Alternative Syntax</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Alternative Syntax</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getAlternativeSyntax()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_AlternativeSyntax();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getExtendsScheme <em>Extends Scheme</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Extends Scheme</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getExtendsScheme()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_ExtendsScheme();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getFirstVersion <em>First Version</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>First Version</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getFirstVersion()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_FirstVersion();

	/**
	 * Returns the meta object for the attribute list '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getLabels <em>Labels</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute list '<em>Labels</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getLabels()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Labels();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getSupportLevel <em>Support Level</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Support Level</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getSupportLevel()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_SupportLevel();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isDeprecated <em>Deprecated</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Deprecated</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#isDeprecated()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Deprecated();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isConsumerOnly <em>Consumer Only</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Consumer Only</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#isConsumerOnly()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_ConsumerOnly();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isProducerOnly <em>Producer Only</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Producer Only</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#isProducerOnly()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_ProducerOnly();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isRemote <em>Remote</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Remote</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#isRemote()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Remote();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isLenientProperties <em>Lenient Properties</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Lenient Properties</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#isLenientProperties()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_LenientProperties();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#isAsync <em>Async</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Async</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#isAsync()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_Async();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getMetadataPath <em>Metadata Path</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Metadata Path</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getMetadataPath()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EAttribute getComponentTwin_MetadataPath();

	/**
	 * Returns the meta object for the reference '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getArtifact <em>Artifact</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Artifact</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getArtifact()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EReference getComponentTwin_Artifact();

	/**
	 * Returns the meta object for the containment reference '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getCapability <em>Capability</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference '<em>Capability</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getCapability()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EReference getComponentTwin_Capability();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getOptions <em>Options</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Options</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getOptions()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EReference getComponentTwin_Options();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getHeaders <em>Headers</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Headers</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getHeaders()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EReference getComponentTwin_Headers();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.ComponentTwin#getTemplates <em>Templates</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Templates</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentTwin#getTemplates()
	 * @see #getComponentTwin()
	 * @generated
	 */
	EReference getComponentTwin_Templates();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Option <em>Option</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Option</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option
	 * @generated
	 */
	EClass getOption();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getName()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getKind <em>Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Kind</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getKind()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Kind();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getDisplayName <em>Display Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Display Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getDisplayName()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_DisplayName();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getDescription <em>Description</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Description</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getDescription()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Description();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getType <em>Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Type</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getType()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Type();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getJavaType <em>Java Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Java Type</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getJavaType()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_JavaType();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#isRequired <em>Required</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Required</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#isRequired()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Required();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getDefaultValue <em>Default Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Default Value</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getDefaultValue()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_DefaultValue();

	/**
	 * Returns the meta object for the attribute list '{@link org.eclipse.fennec.camel.catalog.Option#getEnumValues <em>Enum Values</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute list '<em>Enum Values</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getEnumValues()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_EnumValues();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#isSecret <em>Secret</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Secret</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#isSecret()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Secret();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getGroup <em>Group</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Group</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getGroup()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Group();

	/**
	 * Returns the meta object for the attribute list '{@link org.eclipse.fennec.camel.catalog.Option#getLabels <em>Labels</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute list '<em>Labels</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getLabels()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Labels();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#isDeprecated <em>Deprecated</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Deprecated</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#isDeprecated()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Deprecated();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#isMultiValue <em>Multi Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Multi Value</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#isMultiValue()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_MultiValue();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#getPrefix <em>Prefix</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Prefix</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#getPrefix()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Prefix();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Option#isAutowired <em>Autowired</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Autowired</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Option#isAutowired()
	 * @see #getOption()
	 * @generated
	 */
	EAttribute getOption_Autowired();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.Header <em>Header</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Header</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Header
	 * @generated
	 */
	EClass getHeader();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Header#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Header#getName()
	 * @see #getHeader()
	 * @generated
	 */
	EAttribute getHeader_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Header#getJavaType <em>Java Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Java Type</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Header#getJavaType()
	 * @see #getHeader()
	 * @generated
	 */
	EAttribute getHeader_JavaType();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Header#getDescription <em>Description</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Description</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Header#getDescription()
	 * @see #getHeader()
	 * @generated
	 */
	EAttribute getHeader_Description();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Header#getGroup <em>Group</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Group</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Header#getGroup()
	 * @see #getHeader()
	 * @generated
	 */
	EAttribute getHeader_Group();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Header#getConstantName <em>Constant Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Constant Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Header#getConstantName()
	 * @see #getHeader()
	 * @generated
	 */
	EAttribute getHeader_ConstantName();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.Header#isDeprecated <em>Deprecated</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Deprecated</em>'.
	 * @see org.eclipse.fennec.camel.catalog.Header#isDeprecated()
	 * @see #getHeader()
	 * @generated
	 */
	EAttribute getHeader_Deprecated();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.TargetPlatform <em>Target Platform</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Target Platform</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TargetPlatform
	 * @generated
	 */
	EClass getTargetPlatform();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TargetPlatform#getName()
	 * @see #getTargetPlatform()
	 * @generated
	 */
	EAttribute getTargetPlatform_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getFramework <em>Framework</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Framework</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TargetPlatform#getFramework()
	 * @see #getTargetPlatform()
	 * @generated
	 */
	EAttribute getTargetPlatform_Framework();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getExecutionEnvironment <em>Execution Environment</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Execution Environment</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TargetPlatform#getExecutionEnvironment()
	 * @see #getTargetPlatform()
	 * @generated
	 */
	EAttribute getTargetPlatform_ExecutionEnvironment();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getSystemCapabilities <em>System Capabilities</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>System Capabilities</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TargetPlatform#getSystemCapabilities()
	 * @see #getTargetPlatform()
	 * @generated
	 */
	EReference getTargetPlatform_SystemCapabilities();

	/**
	 * Returns the meta object for the reference list '{@link org.eclipse.fennec.camel.catalog.TargetPlatform#getBaseFeature <em>Base Feature</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Base Feature</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TargetPlatform#getBaseFeature()
	 * @see #getTargetPlatform()
	 * @generated
	 */
	EReference getTargetPlatform_BaseFeature();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.ComponentHull <em>Component Hull</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Component Hull</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentHull
	 * @generated
	 */
	EClass getComponentHull();

	/**
	 * Returns the meta object for the reference '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getComponent <em>Component</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Component</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentHull#getComponent()
	 * @see #getComponentHull()
	 * @generated
	 */
	EReference getComponentHull_Component();

	/**
	 * Returns the meta object for the reference '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getPlatform <em>Platform</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference '<em>Platform</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentHull#getPlatform()
	 * @see #getComponentHull()
	 * @generated
	 */
	EReference getComponentHull_Platform();

	/**
	 * Returns the meta object for the reference list '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getArtifacts <em>Artifacts</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the reference list '<em>Artifacts</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentHull#getArtifacts()
	 * @see #getComponentHull()
	 * @generated
	 */
	EReference getComponentHull_Artifacts();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getResolvedAt <em>Resolved At</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Resolved At</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentHull#getResolvedAt()
	 * @see #getComponentHull()
	 * @generated
	 */
	EAttribute getComponentHull_ResolvedAt();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.ComponentHull#getResolver <em>Resolver</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Resolver</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentHull#getResolver()
	 * @see #getComponentHull()
	 * @generated
	 */
	EAttribute getComponentHull_Resolver();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.RuntimeTemplate <em>Runtime Template</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Runtime Template</em>'.
	 * @see org.eclipse.fennec.camel.catalog.RuntimeTemplate
	 * @generated
	 */
	EClass getRuntimeTemplate();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.RuntimeTemplate#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.RuntimeTemplate#getName()
	 * @see #getRuntimeTemplate()
	 * @generated
	 */
	EAttribute getRuntimeTemplate_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.RuntimeTemplate#getDescription <em>Description</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Description</em>'.
	 * @see org.eclipse.fennec.camel.catalog.RuntimeTemplate#getDescription()
	 * @see #getRuntimeTemplate()
	 * @generated
	 */
	EAttribute getRuntimeTemplate_Description();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.RuntimeTemplate#getAdapter <em>Adapter</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Adapter</em>'.
	 * @see org.eclipse.fennec.camel.catalog.RuntimeTemplate#getAdapter()
	 * @see #getRuntimeTemplate()
	 * @generated
	 */
	EAttribute getRuntimeTemplate_Adapter();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.RuntimeTemplate#getVariables <em>Variables</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Variables</em>'.
	 * @see org.eclipse.fennec.camel.catalog.RuntimeTemplate#getVariables()
	 * @see #getRuntimeTemplate()
	 * @generated
	 */
	EReference getRuntimeTemplate_Variables();

	/**
	 * Returns the meta object for the containment reference list '{@link org.eclipse.fennec.camel.catalog.RuntimeTemplate#getConfigurations <em>Configurations</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the containment reference list '<em>Configurations</em>'.
	 * @see org.eclipse.fennec.camel.catalog.RuntimeTemplate#getConfigurations()
	 * @see #getRuntimeTemplate()
	 * @generated
	 */
	EReference getRuntimeTemplate_Configurations();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.TemplateVariable <em>Template Variable</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Template Variable</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateVariable
	 * @generated
	 */
	EClass getTemplateVariable();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TemplateVariable#getName <em>Name</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Name</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateVariable#getName()
	 * @see #getTemplateVariable()
	 * @generated
	 */
	EAttribute getTemplateVariable_Name();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TemplateVariable#getDescription <em>Description</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Description</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateVariable#getDescription()
	 * @see #getTemplateVariable()
	 * @generated
	 */
	EAttribute getTemplateVariable_Description();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TemplateVariable#isSecret <em>Secret</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Secret</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateVariable#isSecret()
	 * @see #getTemplateVariable()
	 * @generated
	 */
	EAttribute getTemplateVariable_Secret();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TemplateVariable#getDefaultValue <em>Default Value</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Default Value</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateVariable#getDefaultValue()
	 * @see #getTemplateVariable()
	 * @generated
	 */
	EAttribute getTemplateVariable_DefaultValue();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.catalog.TemplateConfiguration <em>Template Configuration</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Template Configuration</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateConfiguration
	 * @generated
	 */
	EClass getTemplateConfiguration();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TemplateConfiguration#getPid <em>Pid</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Pid</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateConfiguration#getPid()
	 * @see #getTemplateConfiguration()
	 * @generated
	 */
	EAttribute getTemplateConfiguration_Pid();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.catalog.TemplateConfiguration#getProperties <em>Properties</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Properties</em>'.
	 * @see org.eclipse.fennec.camel.catalog.TemplateConfiguration#getProperties()
	 * @see #getTemplateConfiguration()
	 * @generated
	 */
	EAttribute getTemplateConfiguration_Properties();

	/**
	 * Returns the meta object for enum '{@link org.eclipse.fennec.camel.catalog.ArtifactOrigin <em>Artifact Origin</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Artifact Origin</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ArtifactOrigin
	 * @generated
	 */
	EEnum getArtifactOrigin();

	/**
	 * Returns the meta object for enum '{@link org.eclipse.fennec.camel.catalog.AttributeType <em>Attribute Type</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Attribute Type</em>'.
	 * @see org.eclipse.fennec.camel.catalog.AttributeType
	 * @generated
	 */
	EEnum getAttributeType();

	/**
	 * Returns the meta object for enum '{@link org.eclipse.fennec.camel.catalog.ComponentKind <em>Component Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Component Kind</em>'.
	 * @see org.eclipse.fennec.camel.catalog.ComponentKind
	 * @generated
	 */
	EEnum getComponentKind();

	/**
	 * Returns the meta object for enum '{@link org.eclipse.fennec.camel.catalog.SupportLevel <em>Support Level</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Support Level</em>'.
	 * @see org.eclipse.fennec.camel.catalog.SupportLevel
	 * @generated
	 */
	EEnum getSupportLevel();

	/**
	 * Returns the meta object for enum '{@link org.eclipse.fennec.camel.catalog.OptionKind <em>Option Kind</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Option Kind</em>'.
	 * @see org.eclipse.fennec.camel.catalog.OptionKind
	 * @generated
	 */
	EEnum getOptionKind();

	/**
	 * Returns the factory that creates the instances of the model.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the factory that creates the instances of the model.
	 * @generated
	 */
	CatalogFactory getCatalogFactory();

	/**
	 * <!-- begin-user-doc -->
	 * Defines literals for the meta objects that represent
	 * <ul>
	 *   <li>each class,</li>
	 *   <li>each feature of each class,</li>
	 *   <li>each operation of each class,</li>
	 *   <li>each enum,</li>
	 *   <li>and each data type</li>
	 * </ul>
	 * <!-- end-user-doc -->
	 * @generated
	 */
	interface Literals {
		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl <em>Catalog</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getCatalog()
		 * @generated
		 */
		EClass CATALOG = eINSTANCE.getCatalog();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CATALOG__NAME = eINSTANCE.getCatalog_Name();

		/**
		 * The meta object literal for the '<em><b>Version</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CATALOG__VERSION = eINSTANCE.getCatalog_Version();

		/**
		 * The meta object literal for the '<em><b>Camel Version</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CATALOG__CAMEL_VERSION = eINSTANCE.getCatalog_CamelVersion();

		/**
		 * The meta object literal for the '<em><b>Generated At</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CATALOG__GENERATED_AT = eINSTANCE.getCatalog_GeneratedAt();

		/**
		 * The meta object literal for the '<em><b>Generator</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute CATALOG__GENERATOR = eINSTANCE.getCatalog_Generator();

		/**
		 * The meta object literal for the '<em><b>Repositories</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CATALOG__REPOSITORIES = eINSTANCE.getCatalog_Repositories();

		/**
		 * The meta object literal for the '<em><b>Artifacts</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CATALOG__ARTIFACTS = eINSTANCE.getCatalog_Artifacts();

		/**
		 * The meta object literal for the '<em><b>Components</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CATALOG__COMPONENTS = eINSTANCE.getCatalog_Components();

		/**
		 * The meta object literal for the '<em><b>Platforms</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CATALOG__PLATFORMS = eINSTANCE.getCatalog_Platforms();

		/**
		 * The meta object literal for the '<em><b>Hulls</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CATALOG__HULLS = eINSTANCE.getCatalog_Hulls();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.RepositoryImpl <em>Repository</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.RepositoryImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getRepository()
		 * @generated
		 */
		EClass REPOSITORY = eINSTANCE.getRepository();

		/**
		 * The meta object literal for the '<em><b>Id</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute REPOSITORY__ID = eINSTANCE.getRepository_Id();

		/**
		 * The meta object literal for the '<em><b>Url</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute REPOSITORY__URL = eINSTANCE.getRepository_Url();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl <em>Artifact</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.ArtifactImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getArtifact()
		 * @generated
		 */
		EClass ARTIFACT = eINSTANCE.getArtifact();

		/**
		 * The meta object literal for the '<em><b>Group Id</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__GROUP_ID = eINSTANCE.getArtifact_GroupId();

		/**
		 * The meta object literal for the '<em><b>Artifact Id</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__ARTIFACT_ID = eINSTANCE.getArtifact_ArtifactId();

		/**
		 * The meta object literal for the '<em><b>Version</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__VERSION = eINSTANCE.getArtifact_Version();

		/**
		 * The meta object literal for the '<em><b>Classifier</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__CLASSIFIER = eINSTANCE.getArtifact_Classifier();

		/**
		 * The meta object literal for the '<em><b>Type</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__TYPE = eINSTANCE.getArtifact_Type();

		/**
		 * The meta object literal for the '<em><b>Digest</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__DIGEST = eINSTANCE.getArtifact_Digest();

		/**
		 * The meta object literal for the '<em><b>Digest Algorithm</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__DIGEST_ALGORITHM = eINSTANCE.getArtifact_DigestAlgorithm();

		/**
		 * The meta object literal for the '<em><b>Repository</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ARTIFACT__REPOSITORY = eINSTANCE.getArtifact_Repository();

		/**
		 * The meta object literal for the '<em><b>Location</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__LOCATION = eINSTANCE.getArtifact_Location();

		/**
		 * The meta object literal for the '<em><b>Bsn</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__BSN = eINSTANCE.getArtifact_Bsn();

		/**
		 * The meta object literal for the '<em><b>Bundle Version</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__BUNDLE_VERSION = eINSTANCE.getArtifact_BundleVersion();

		/**
		 * The meta object literal for the '<em><b>Origin</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ARTIFACT__ORIGIN = eINSTANCE.getArtifact_Origin();

		/**
		 * The meta object literal for the '<em><b>Wrap</b></em>' containment reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ARTIFACT__WRAP = eINSTANCE.getArtifact_Wrap();

		/**
		 * The meta object literal for the '<em><b>Capabilities</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ARTIFACT__CAPABILITIES = eINSTANCE.getArtifact_Capabilities();

		/**
		 * The meta object literal for the '<em><b>Requirements</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ARTIFACT__REQUIREMENTS = eINSTANCE.getArtifact_Requirements();

		/**
		 * The meta object literal for the '<em><b>Companions</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference ARTIFACT__COMPANIONS = eINSTANCE.getArtifact_Companions();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.WrapInstructionImpl <em>Wrap Instruction</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.WrapInstructionImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getWrapInstruction()
		 * @generated
		 */
		EClass WRAP_INSTRUCTION = eINSTANCE.getWrapInstruction();

		/**
		 * The meta object literal for the '<em><b>Source</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute WRAP_INSTRUCTION__SOURCE = eINSTANCE.getWrapInstruction_Source();

		/**
		 * The meta object literal for the '<em><b>Instructions</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference WRAP_INSTRUCTION__INSTRUCTIONS = eINSTANCE.getWrapInstruction_Instructions();

		/**
		 * The meta object literal for the '<em><b>Original Digest</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute WRAP_INSTRUCTION__ORIGINAL_DIGEST = eINSTANCE.getWrapInstruction_OriginalDigest();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.EntryImpl <em>Entry</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.EntryImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getEntry()
		 * @generated
		 */
		EClass ENTRY = eINSTANCE.getEntry();

		/**
		 * The meta object literal for the '<em><b>Key</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ENTRY__KEY = eINSTANCE.getEntry_Key();

		/**
		 * The meta object literal for the '<em><b>Value</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ENTRY__VALUE = eINSTANCE.getEntry_Value();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.NamespacedImpl <em>Namespaced</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.NamespacedImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getNamespaced()
		 * @generated
		 */
		EClass NAMESPACED = eINSTANCE.getNamespaced();

		/**
		 * The meta object literal for the '<em><b>Namespace</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute NAMESPACED__NAMESPACE = eINSTANCE.getNamespaced_Namespace();

		/**
		 * The meta object literal for the '<em><b>Attributes</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference NAMESPACED__ATTRIBUTES = eINSTANCE.getNamespaced_Attributes();

		/**
		 * The meta object literal for the '<em><b>Directives</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference NAMESPACED__DIRECTIVES = eINSTANCE.getNamespaced_Directives();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.CapabilityImpl <em>Capability</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.CapabilityImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getCapability()
		 * @generated
		 */
		EClass CAPABILITY = eINSTANCE.getCapability();

		/**
		 * The meta object literal for the '<em><b>Resource</b></em>' container reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference CAPABILITY__RESOURCE = eINSTANCE.getCapability_Resource();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.RequirementImpl <em>Requirement</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.RequirementImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getRequirement()
		 * @generated
		 */
		EClass REQUIREMENT = eINSTANCE.getRequirement();

		/**
		 * The meta object literal for the '<em><b>Resource</b></em>' container reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference REQUIREMENT__RESOURCE = eINSTANCE.getRequirement_Resource();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.AttributeImpl <em>Attribute</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.AttributeImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getAttribute()
		 * @generated
		 */
		EClass ATTRIBUTE = eINSTANCE.getAttribute();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ATTRIBUTE__NAME = eINSTANCE.getAttribute_Name();

		/**
		 * The meta object literal for the '<em><b>Type</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ATTRIBUTE__TYPE = eINSTANCE.getAttribute_Type();

		/**
		 * The meta object literal for the '<em><b>Value</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ATTRIBUTE__VALUE = eINSTANCE.getAttribute_Value();

		/**
		 * The meta object literal for the '<em><b>Values</b></em>' attribute list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute ATTRIBUTE__VALUES = eINSTANCE.getAttribute_Values();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.DirectiveImpl <em>Directive</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.DirectiveImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getDirective()
		 * @generated
		 */
		EClass DIRECTIVE = eINSTANCE.getDirective();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DIRECTIVE__NAME = eINSTANCE.getDirective_Name();

		/**
		 * The meta object literal for the '<em><b>Value</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DIRECTIVE__VALUE = eINSTANCE.getDirective_Value();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl <em>Component Twin</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getComponentTwin()
		 * @generated
		 */
		EClass COMPONENT_TWIN = eINSTANCE.getComponentTwin();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__NAME = eINSTANCE.getComponentTwin_Name();

		/**
		 * The meta object literal for the '<em><b>Kind</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__KIND = eINSTANCE.getComponentTwin_Kind();

		/**
		 * The meta object literal for the '<em><b>Title</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__TITLE = eINSTANCE.getComponentTwin_Title();

		/**
		 * The meta object literal for the '<em><b>Description</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__DESCRIPTION = eINSTANCE.getComponentTwin_Description();

		/**
		 * The meta object literal for the '<em><b>Java Type</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__JAVA_TYPE = eINSTANCE.getComponentTwin_JavaType();

		/**
		 * The meta object literal for the '<em><b>Syntax</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__SYNTAX = eINSTANCE.getComponentTwin_Syntax();

		/**
		 * The meta object literal for the '<em><b>Alternative Syntax</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__ALTERNATIVE_SYNTAX = eINSTANCE.getComponentTwin_AlternativeSyntax();

		/**
		 * The meta object literal for the '<em><b>Extends Scheme</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__EXTENDS_SCHEME = eINSTANCE.getComponentTwin_ExtendsScheme();

		/**
		 * The meta object literal for the '<em><b>First Version</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__FIRST_VERSION = eINSTANCE.getComponentTwin_FirstVersion();

		/**
		 * The meta object literal for the '<em><b>Labels</b></em>' attribute list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__LABELS = eINSTANCE.getComponentTwin_Labels();

		/**
		 * The meta object literal for the '<em><b>Support Level</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__SUPPORT_LEVEL = eINSTANCE.getComponentTwin_SupportLevel();

		/**
		 * The meta object literal for the '<em><b>Deprecated</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__DEPRECATED = eINSTANCE.getComponentTwin_Deprecated();

		/**
		 * The meta object literal for the '<em><b>Consumer Only</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__CONSUMER_ONLY = eINSTANCE.getComponentTwin_ConsumerOnly();

		/**
		 * The meta object literal for the '<em><b>Producer Only</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__PRODUCER_ONLY = eINSTANCE.getComponentTwin_ProducerOnly();

		/**
		 * The meta object literal for the '<em><b>Remote</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__REMOTE = eINSTANCE.getComponentTwin_Remote();

		/**
		 * The meta object literal for the '<em><b>Lenient Properties</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__LENIENT_PROPERTIES = eINSTANCE.getComponentTwin_LenientProperties();

		/**
		 * The meta object literal for the '<em><b>Async</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__ASYNC = eINSTANCE.getComponentTwin_Async();

		/**
		 * The meta object literal for the '<em><b>Metadata Path</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_TWIN__METADATA_PATH = eINSTANCE.getComponentTwin_MetadataPath();

		/**
		 * The meta object literal for the '<em><b>Artifact</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_TWIN__ARTIFACT = eINSTANCE.getComponentTwin_Artifact();

		/**
		 * The meta object literal for the '<em><b>Capability</b></em>' containment reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_TWIN__CAPABILITY = eINSTANCE.getComponentTwin_Capability();

		/**
		 * The meta object literal for the '<em><b>Options</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_TWIN__OPTIONS = eINSTANCE.getComponentTwin_Options();

		/**
		 * The meta object literal for the '<em><b>Headers</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_TWIN__HEADERS = eINSTANCE.getComponentTwin_Headers();

		/**
		 * The meta object literal for the '<em><b>Templates</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_TWIN__TEMPLATES = eINSTANCE.getComponentTwin_Templates();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.OptionImpl <em>Option</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.OptionImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getOption()
		 * @generated
		 */
		EClass OPTION = eINSTANCE.getOption();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__NAME = eINSTANCE.getOption_Name();

		/**
		 * The meta object literal for the '<em><b>Kind</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__KIND = eINSTANCE.getOption_Kind();

		/**
		 * The meta object literal for the '<em><b>Display Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__DISPLAY_NAME = eINSTANCE.getOption_DisplayName();

		/**
		 * The meta object literal for the '<em><b>Description</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__DESCRIPTION = eINSTANCE.getOption_Description();

		/**
		 * The meta object literal for the '<em><b>Type</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__TYPE = eINSTANCE.getOption_Type();

		/**
		 * The meta object literal for the '<em><b>Java Type</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__JAVA_TYPE = eINSTANCE.getOption_JavaType();

		/**
		 * The meta object literal for the '<em><b>Required</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__REQUIRED = eINSTANCE.getOption_Required();

		/**
		 * The meta object literal for the '<em><b>Default Value</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__DEFAULT_VALUE = eINSTANCE.getOption_DefaultValue();

		/**
		 * The meta object literal for the '<em><b>Enum Values</b></em>' attribute list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__ENUM_VALUES = eINSTANCE.getOption_EnumValues();

		/**
		 * The meta object literal for the '<em><b>Secret</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__SECRET = eINSTANCE.getOption_Secret();

		/**
		 * The meta object literal for the '<em><b>Group</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__GROUP = eINSTANCE.getOption_Group();

		/**
		 * The meta object literal for the '<em><b>Labels</b></em>' attribute list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__LABELS = eINSTANCE.getOption_Labels();

		/**
		 * The meta object literal for the '<em><b>Deprecated</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__DEPRECATED = eINSTANCE.getOption_Deprecated();

		/**
		 * The meta object literal for the '<em><b>Multi Value</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__MULTI_VALUE = eINSTANCE.getOption_MultiValue();

		/**
		 * The meta object literal for the '<em><b>Prefix</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__PREFIX = eINSTANCE.getOption_Prefix();

		/**
		 * The meta object literal for the '<em><b>Autowired</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute OPTION__AUTOWIRED = eINSTANCE.getOption_Autowired();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.HeaderImpl <em>Header</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.HeaderImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getHeader()
		 * @generated
		 */
		EClass HEADER = eINSTANCE.getHeader();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute HEADER__NAME = eINSTANCE.getHeader_Name();

		/**
		 * The meta object literal for the '<em><b>Java Type</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute HEADER__JAVA_TYPE = eINSTANCE.getHeader_JavaType();

		/**
		 * The meta object literal for the '<em><b>Description</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute HEADER__DESCRIPTION = eINSTANCE.getHeader_Description();

		/**
		 * The meta object literal for the '<em><b>Group</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute HEADER__GROUP = eINSTANCE.getHeader_Group();

		/**
		 * The meta object literal for the '<em><b>Constant Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute HEADER__CONSTANT_NAME = eINSTANCE.getHeader_ConstantName();

		/**
		 * The meta object literal for the '<em><b>Deprecated</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute HEADER__DEPRECATED = eINSTANCE.getHeader_Deprecated();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl <em>Target Platform</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getTargetPlatform()
		 * @generated
		 */
		EClass TARGET_PLATFORM = eINSTANCE.getTargetPlatform();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TARGET_PLATFORM__NAME = eINSTANCE.getTargetPlatform_Name();

		/**
		 * The meta object literal for the '<em><b>Framework</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TARGET_PLATFORM__FRAMEWORK = eINSTANCE.getTargetPlatform_Framework();

		/**
		 * The meta object literal for the '<em><b>Execution Environment</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TARGET_PLATFORM__EXECUTION_ENVIRONMENT = eINSTANCE.getTargetPlatform_ExecutionEnvironment();

		/**
		 * The meta object literal for the '<em><b>System Capabilities</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference TARGET_PLATFORM__SYSTEM_CAPABILITIES = eINSTANCE.getTargetPlatform_SystemCapabilities();

		/**
		 * The meta object literal for the '<em><b>Base Feature</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference TARGET_PLATFORM__BASE_FEATURE = eINSTANCE.getTargetPlatform_BaseFeature();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.ComponentHullImpl <em>Component Hull</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.ComponentHullImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getComponentHull()
		 * @generated
		 */
		EClass COMPONENT_HULL = eINSTANCE.getComponentHull();

		/**
		 * The meta object literal for the '<em><b>Component</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_HULL__COMPONENT = eINSTANCE.getComponentHull_Component();

		/**
		 * The meta object literal for the '<em><b>Platform</b></em>' reference feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_HULL__PLATFORM = eINSTANCE.getComponentHull_Platform();

		/**
		 * The meta object literal for the '<em><b>Artifacts</b></em>' reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference COMPONENT_HULL__ARTIFACTS = eINSTANCE.getComponentHull_Artifacts();

		/**
		 * The meta object literal for the '<em><b>Resolved At</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_HULL__RESOLVED_AT = eINSTANCE.getComponentHull_ResolvedAt();

		/**
		 * The meta object literal for the '<em><b>Resolver</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute COMPONENT_HULL__RESOLVER = eINSTANCE.getComponentHull_Resolver();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.RuntimeTemplateImpl <em>Runtime Template</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.RuntimeTemplateImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getRuntimeTemplate()
		 * @generated
		 */
		EClass RUNTIME_TEMPLATE = eINSTANCE.getRuntimeTemplate();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute RUNTIME_TEMPLATE__NAME = eINSTANCE.getRuntimeTemplate_Name();

		/**
		 * The meta object literal for the '<em><b>Description</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute RUNTIME_TEMPLATE__DESCRIPTION = eINSTANCE.getRuntimeTemplate_Description();

		/**
		 * The meta object literal for the '<em><b>Adapter</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute RUNTIME_TEMPLATE__ADAPTER = eINSTANCE.getRuntimeTemplate_Adapter();

		/**
		 * The meta object literal for the '<em><b>Variables</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference RUNTIME_TEMPLATE__VARIABLES = eINSTANCE.getRuntimeTemplate_Variables();

		/**
		 * The meta object literal for the '<em><b>Configurations</b></em>' containment reference list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EReference RUNTIME_TEMPLATE__CONFIGURATIONS = eINSTANCE.getRuntimeTemplate_Configurations();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.TemplateVariableImpl <em>Template Variable</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.TemplateVariableImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getTemplateVariable()
		 * @generated
		 */
		EClass TEMPLATE_VARIABLE = eINSTANCE.getTemplateVariable();

		/**
		 * The meta object literal for the '<em><b>Name</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TEMPLATE_VARIABLE__NAME = eINSTANCE.getTemplateVariable_Name();

		/**
		 * The meta object literal for the '<em><b>Description</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TEMPLATE_VARIABLE__DESCRIPTION = eINSTANCE.getTemplateVariable_Description();

		/**
		 * The meta object literal for the '<em><b>Secret</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TEMPLATE_VARIABLE__SECRET = eINSTANCE.getTemplateVariable_Secret();

		/**
		 * The meta object literal for the '<em><b>Default Value</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TEMPLATE_VARIABLE__DEFAULT_VALUE = eINSTANCE.getTemplateVariable_DefaultValue();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.impl.TemplateConfigurationImpl <em>Template Configuration</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.impl.TemplateConfigurationImpl
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getTemplateConfiguration()
		 * @generated
		 */
		EClass TEMPLATE_CONFIGURATION = eINSTANCE.getTemplateConfiguration();

		/**
		 * The meta object literal for the '<em><b>Pid</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TEMPLATE_CONFIGURATION__PID = eINSTANCE.getTemplateConfiguration_Pid();

		/**
		 * The meta object literal for the '<em><b>Properties</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute TEMPLATE_CONFIGURATION__PROPERTIES = eINSTANCE.getTemplateConfiguration_Properties();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.ArtifactOrigin <em>Artifact Origin</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.ArtifactOrigin
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getArtifactOrigin()
		 * @generated
		 */
		EEnum ARTIFACT_ORIGIN = eINSTANCE.getArtifactOrigin();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.AttributeType <em>Attribute Type</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.AttributeType
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getAttributeType()
		 * @generated
		 */
		EEnum ATTRIBUTE_TYPE = eINSTANCE.getAttributeType();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.ComponentKind <em>Component Kind</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.ComponentKind
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getComponentKind()
		 * @generated
		 */
		EEnum COMPONENT_KIND = eINSTANCE.getComponentKind();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.SupportLevel <em>Support Level</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.SupportLevel
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getSupportLevel()
		 * @generated
		 */
		EEnum SUPPORT_LEVEL = eINSTANCE.getSupportLevel();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.catalog.OptionKind <em>Option Kind</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.catalog.OptionKind
		 * @see org.eclipse.fennec.camel.catalog.impl.CatalogPackageImpl#getOptionKind()
		 * @generated
		 */
		EEnum OPTION_KIND = eINSTANCE.getOptionKind();

	}

} //CatalogPackage
