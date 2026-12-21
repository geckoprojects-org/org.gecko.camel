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
package org.eclipse.fennec.camel.catalog.impl;

import java.util.Collection;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;
import org.eclipse.emf.ecore.impl.MinimalEObjectImpl;

import org.eclipse.emf.ecore.util.EDataTypeUniqueEList;
import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Capability;
import org.eclipse.fennec.camel.catalog.CatalogPackage;
import org.eclipse.fennec.camel.catalog.ComponentKind;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.Header;
import org.eclipse.fennec.camel.catalog.Option;
import org.eclipse.fennec.camel.catalog.RuntimeTemplate;
import org.eclipse.fennec.camel.catalog.SupportLevel;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Component Twin</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getName <em>Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getKind <em>Kind</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getTitle <em>Title</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getDescription <em>Description</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getJavaType <em>Java Type</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getSyntax <em>Syntax</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getAlternativeSyntax <em>Alternative Syntax</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getExtendsScheme <em>Extends Scheme</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getFirstVersion <em>First Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getLabels <em>Labels</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getSupportLevel <em>Support Level</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#isDeprecated <em>Deprecated</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#isConsumerOnly <em>Consumer Only</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#isProducerOnly <em>Producer Only</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#isRemote <em>Remote</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#isLenientProperties <em>Lenient Properties</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#isAsync <em>Async</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getMetadataPath <em>Metadata Path</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getArtifact <em>Artifact</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getCapability <em>Capability</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getOptions <em>Options</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getHeaders <em>Headers</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ComponentTwinImpl#getTemplates <em>Templates</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ComponentTwinImpl extends MinimalEObjectImpl.Container implements ComponentTwin {
	/**
	 * The default value of the '{@link #getName() <em>Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getName()
	 * @generated
	 * @ordered
	 */
	protected static final String NAME_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getName() <em>Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getName()
	 * @generated
	 * @ordered
	 */
	protected String name = NAME_EDEFAULT;

	/**
	 * The default value of the '{@link #getKind() <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getKind()
	 * @generated
	 * @ordered
	 */
	protected static final ComponentKind KIND_EDEFAULT = ComponentKind.COMPONENT;

	/**
	 * The cached value of the '{@link #getKind() <em>Kind</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getKind()
	 * @generated
	 * @ordered
	 */
	protected ComponentKind kind = KIND_EDEFAULT;

	/**
	 * This is true if the Kind attribute has been set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	protected boolean kindESet;

	/**
	 * The default value of the '{@link #getTitle() <em>Title</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTitle()
	 * @generated
	 * @ordered
	 */
	protected static final String TITLE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getTitle() <em>Title</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTitle()
	 * @generated
	 * @ordered
	 */
	protected String title = TITLE_EDEFAULT;

	/**
	 * The default value of the '{@link #getDescription() <em>Description</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDescription()
	 * @generated
	 * @ordered
	 */
	protected static final String DESCRIPTION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getDescription() <em>Description</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDescription()
	 * @generated
	 * @ordered
	 */
	protected String description = DESCRIPTION_EDEFAULT;

	/**
	 * The default value of the '{@link #getJavaType() <em>Java Type</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getJavaType()
	 * @generated
	 * @ordered
	 */
	protected static final String JAVA_TYPE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getJavaType() <em>Java Type</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getJavaType()
	 * @generated
	 * @ordered
	 */
	protected String javaType = JAVA_TYPE_EDEFAULT;

	/**
	 * The default value of the '{@link #getSyntax() <em>Syntax</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSyntax()
	 * @generated
	 * @ordered
	 */
	protected static final String SYNTAX_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getSyntax() <em>Syntax</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSyntax()
	 * @generated
	 * @ordered
	 */
	protected String syntax = SYNTAX_EDEFAULT;

	/**
	 * The default value of the '{@link #getAlternativeSyntax() <em>Alternative Syntax</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getAlternativeSyntax()
	 * @generated
	 * @ordered
	 */
	protected static final String ALTERNATIVE_SYNTAX_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getAlternativeSyntax() <em>Alternative Syntax</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getAlternativeSyntax()
	 * @generated
	 * @ordered
	 */
	protected String alternativeSyntax = ALTERNATIVE_SYNTAX_EDEFAULT;

	/**
	 * The default value of the '{@link #getExtendsScheme() <em>Extends Scheme</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getExtendsScheme()
	 * @generated
	 * @ordered
	 */
	protected static final String EXTENDS_SCHEME_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getExtendsScheme() <em>Extends Scheme</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getExtendsScheme()
	 * @generated
	 * @ordered
	 */
	protected String extendsScheme = EXTENDS_SCHEME_EDEFAULT;

	/**
	 * The default value of the '{@link #getFirstVersion() <em>First Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFirstVersion()
	 * @generated
	 * @ordered
	 */
	protected static final String FIRST_VERSION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getFirstVersion() <em>First Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFirstVersion()
	 * @generated
	 * @ordered
	 */
	protected String firstVersion = FIRST_VERSION_EDEFAULT;

	/**
	 * The cached value of the '{@link #getLabels() <em>Labels</em>}' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getLabels()
	 * @generated
	 * @ordered
	 */
	protected EList<String> labels;

	/**
	 * The default value of the '{@link #getSupportLevel() <em>Support Level</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSupportLevel()
	 * @generated
	 * @ordered
	 */
	protected static final SupportLevel SUPPORT_LEVEL_EDEFAULT = SupportLevel.STABLE;

	/**
	 * The cached value of the '{@link #getSupportLevel() <em>Support Level</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSupportLevel()
	 * @generated
	 * @ordered
	 */
	protected SupportLevel supportLevel = SUPPORT_LEVEL_EDEFAULT;

	/**
	 * This is true if the Support Level attribute has been set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	protected boolean supportLevelESet;

	/**
	 * The default value of the '{@link #isDeprecated() <em>Deprecated</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isDeprecated()
	 * @generated
	 * @ordered
	 */
	protected static final boolean DEPRECATED_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isDeprecated() <em>Deprecated</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isDeprecated()
	 * @generated
	 * @ordered
	 */
	protected boolean deprecated = DEPRECATED_EDEFAULT;

	/**
	 * The default value of the '{@link #isConsumerOnly() <em>Consumer Only</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isConsumerOnly()
	 * @generated
	 * @ordered
	 */
	protected static final boolean CONSUMER_ONLY_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isConsumerOnly() <em>Consumer Only</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isConsumerOnly()
	 * @generated
	 * @ordered
	 */
	protected boolean consumerOnly = CONSUMER_ONLY_EDEFAULT;

	/**
	 * The default value of the '{@link #isProducerOnly() <em>Producer Only</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isProducerOnly()
	 * @generated
	 * @ordered
	 */
	protected static final boolean PRODUCER_ONLY_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isProducerOnly() <em>Producer Only</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isProducerOnly()
	 * @generated
	 * @ordered
	 */
	protected boolean producerOnly = PRODUCER_ONLY_EDEFAULT;

	/**
	 * The default value of the '{@link #isRemote() <em>Remote</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isRemote()
	 * @generated
	 * @ordered
	 */
	protected static final boolean REMOTE_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isRemote() <em>Remote</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isRemote()
	 * @generated
	 * @ordered
	 */
	protected boolean remote = REMOTE_EDEFAULT;

	/**
	 * The default value of the '{@link #isLenientProperties() <em>Lenient Properties</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isLenientProperties()
	 * @generated
	 * @ordered
	 */
	protected static final boolean LENIENT_PROPERTIES_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isLenientProperties() <em>Lenient Properties</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isLenientProperties()
	 * @generated
	 * @ordered
	 */
	protected boolean lenientProperties = LENIENT_PROPERTIES_EDEFAULT;

	/**
	 * The default value of the '{@link #isAsync() <em>Async</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isAsync()
	 * @generated
	 * @ordered
	 */
	protected static final boolean ASYNC_EDEFAULT = false;

	/**
	 * The cached value of the '{@link #isAsync() <em>Async</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #isAsync()
	 * @generated
	 * @ordered
	 */
	protected boolean async = ASYNC_EDEFAULT;

	/**
	 * The default value of the '{@link #getMetadataPath() <em>Metadata Path</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getMetadataPath()
	 * @generated
	 * @ordered
	 */
	protected static final String METADATA_PATH_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getMetadataPath() <em>Metadata Path</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getMetadataPath()
	 * @generated
	 * @ordered
	 */
	protected String metadataPath = METADATA_PATH_EDEFAULT;

	/**
	 * The cached value of the '{@link #getArtifact() <em>Artifact</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getArtifact()
	 * @generated
	 * @ordered
	 */
	protected Artifact artifact;

	/**
	 * The cached value of the '{@link #getCapability() <em>Capability</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCapability()
	 * @generated
	 * @ordered
	 */
	protected Capability capability;

	/**
	 * The cached value of the '{@link #getOptions() <em>Options</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOptions()
	 * @generated
	 * @ordered
	 */
	protected EList<Option> options;

	/**
	 * The cached value of the '{@link #getHeaders() <em>Headers</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getHeaders()
	 * @generated
	 * @ordered
	 */
	protected EList<Header> headers;

	/**
	 * The cached value of the '{@link #getTemplates() <em>Templates</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getTemplates()
	 * @generated
	 * @ordered
	 */
	protected EList<RuntimeTemplate> templates;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ComponentTwinImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return CatalogPackage.Literals.COMPONENT_TWIN;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getName() {
		return name;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setName(String newName) {
		String oldName = name;
		name = newName;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__NAME, oldName, name));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public ComponentKind getKind() {
		return kind;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setKind(ComponentKind newKind) {
		ComponentKind oldKind = kind;
		kind = newKind == null ? KIND_EDEFAULT : newKind;
		boolean oldKindESet = kindESet;
		kindESet = true;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__KIND, oldKind, kind, !oldKindESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void unsetKind() {
		ComponentKind oldKind = kind;
		boolean oldKindESet = kindESet;
		kind = KIND_EDEFAULT;
		kindESet = false;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.UNSET, CatalogPackage.COMPONENT_TWIN__KIND, oldKind, KIND_EDEFAULT, oldKindESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isSetKind() {
		return kindESet;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getTitle() {
		return title;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setTitle(String newTitle) {
		String oldTitle = title;
		title = newTitle;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__TITLE, oldTitle, title));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getDescription() {
		return description;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setDescription(String newDescription) {
		String oldDescription = description;
		description = newDescription;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__DESCRIPTION, oldDescription, description));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getJavaType() {
		return javaType;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setJavaType(String newJavaType) {
		String oldJavaType = javaType;
		javaType = newJavaType;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__JAVA_TYPE, oldJavaType, javaType));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getSyntax() {
		return syntax;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSyntax(String newSyntax) {
		String oldSyntax = syntax;
		syntax = newSyntax;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__SYNTAX, oldSyntax, syntax));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getAlternativeSyntax() {
		return alternativeSyntax;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setAlternativeSyntax(String newAlternativeSyntax) {
		String oldAlternativeSyntax = alternativeSyntax;
		alternativeSyntax = newAlternativeSyntax;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__ALTERNATIVE_SYNTAX, oldAlternativeSyntax, alternativeSyntax));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getExtendsScheme() {
		return extendsScheme;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setExtendsScheme(String newExtendsScheme) {
		String oldExtendsScheme = extendsScheme;
		extendsScheme = newExtendsScheme;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__EXTENDS_SCHEME, oldExtendsScheme, extendsScheme));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getFirstVersion() {
		return firstVersion;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setFirstVersion(String newFirstVersion) {
		String oldFirstVersion = firstVersion;
		firstVersion = newFirstVersion;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__FIRST_VERSION, oldFirstVersion, firstVersion));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<String> getLabels() {
		if (labels == null) {
			labels = new EDataTypeUniqueEList<String>(String.class, this, CatalogPackage.COMPONENT_TWIN__LABELS);
		}
		return labels;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public SupportLevel getSupportLevel() {
		return supportLevel;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSupportLevel(SupportLevel newSupportLevel) {
		SupportLevel oldSupportLevel = supportLevel;
		supportLevel = newSupportLevel == null ? SUPPORT_LEVEL_EDEFAULT : newSupportLevel;
		boolean oldSupportLevelESet = supportLevelESet;
		supportLevelESet = true;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__SUPPORT_LEVEL, oldSupportLevel, supportLevel, !oldSupportLevelESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void unsetSupportLevel() {
		SupportLevel oldSupportLevel = supportLevel;
		boolean oldSupportLevelESet = supportLevelESet;
		supportLevel = SUPPORT_LEVEL_EDEFAULT;
		supportLevelESet = false;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.UNSET, CatalogPackage.COMPONENT_TWIN__SUPPORT_LEVEL, oldSupportLevel, SUPPORT_LEVEL_EDEFAULT, oldSupportLevelESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isSetSupportLevel() {
		return supportLevelESet;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isDeprecated() {
		return deprecated;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setDeprecated(boolean newDeprecated) {
		boolean oldDeprecated = deprecated;
		deprecated = newDeprecated;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__DEPRECATED, oldDeprecated, deprecated));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isConsumerOnly() {
		return consumerOnly;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setConsumerOnly(boolean newConsumerOnly) {
		boolean oldConsumerOnly = consumerOnly;
		consumerOnly = newConsumerOnly;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__CONSUMER_ONLY, oldConsumerOnly, consumerOnly));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isProducerOnly() {
		return producerOnly;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setProducerOnly(boolean newProducerOnly) {
		boolean oldProducerOnly = producerOnly;
		producerOnly = newProducerOnly;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__PRODUCER_ONLY, oldProducerOnly, producerOnly));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isRemote() {
		return remote;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setRemote(boolean newRemote) {
		boolean oldRemote = remote;
		remote = newRemote;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__REMOTE, oldRemote, remote));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isLenientProperties() {
		return lenientProperties;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setLenientProperties(boolean newLenientProperties) {
		boolean oldLenientProperties = lenientProperties;
		lenientProperties = newLenientProperties;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__LENIENT_PROPERTIES, oldLenientProperties, lenientProperties));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isAsync() {
		return async;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setAsync(boolean newAsync) {
		boolean oldAsync = async;
		async = newAsync;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__ASYNC, oldAsync, async));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getMetadataPath() {
		return metadataPath;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setMetadataPath(String newMetadataPath) {
		String oldMetadataPath = metadataPath;
		metadataPath = newMetadataPath;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__METADATA_PATH, oldMetadataPath, metadataPath));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Artifact getArtifact() {
		if (artifact != null && artifact.eIsProxy()) {
			InternalEObject oldArtifact = (InternalEObject)artifact;
			artifact = (Artifact)eResolveProxy(oldArtifact);
			if (artifact != oldArtifact) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, CatalogPackage.COMPONENT_TWIN__ARTIFACT, oldArtifact, artifact));
			}
		}
		return artifact;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public Artifact basicGetArtifact() {
		return artifact;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setArtifact(Artifact newArtifact) {
		Artifact oldArtifact = artifact;
		artifact = newArtifact;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__ARTIFACT, oldArtifact, artifact));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Capability getCapability() {
		return capability;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetCapability(Capability newCapability, NotificationChain msgs) {
		Capability oldCapability = capability;
		capability = newCapability;
		if (eNotificationRequired()) {
			ENotificationImpl notification = new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__CAPABILITY, oldCapability, newCapability);
			if (msgs == null) msgs = notification; else msgs.add(notification);
		}
		return msgs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setCapability(Capability newCapability) {
		if (newCapability != capability) {
			NotificationChain msgs = null;
			if (capability != null)
				msgs = ((InternalEObject)capability).eInverseRemove(this, EOPPOSITE_FEATURE_BASE - CatalogPackage.COMPONENT_TWIN__CAPABILITY, null, msgs);
			if (newCapability != null)
				msgs = ((InternalEObject)newCapability).eInverseAdd(this, EOPPOSITE_FEATURE_BASE - CatalogPackage.COMPONENT_TWIN__CAPABILITY, null, msgs);
			msgs = basicSetCapability(newCapability, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.COMPONENT_TWIN__CAPABILITY, newCapability, newCapability));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Option> getOptions() {
		if (options == null) {
			options = new EObjectContainmentEList<Option>(Option.class, this, CatalogPackage.COMPONENT_TWIN__OPTIONS);
		}
		return options;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Header> getHeaders() {
		if (headers == null) {
			headers = new EObjectContainmentEList<Header>(Header.class, this, CatalogPackage.COMPONENT_TWIN__HEADERS);
		}
		return headers;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<RuntimeTemplate> getTemplates() {
		if (templates == null) {
			templates = new EObjectContainmentEList<RuntimeTemplate>(RuntimeTemplate.class, this, CatalogPackage.COMPONENT_TWIN__TEMPLATES);
		}
		return templates;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case CatalogPackage.COMPONENT_TWIN__CAPABILITY:
				return basicSetCapability(null, msgs);
			case CatalogPackage.COMPONENT_TWIN__OPTIONS:
				return ((InternalEList<?>)getOptions()).basicRemove(otherEnd, msgs);
			case CatalogPackage.COMPONENT_TWIN__HEADERS:
				return ((InternalEList<?>)getHeaders()).basicRemove(otherEnd, msgs);
			case CatalogPackage.COMPONENT_TWIN__TEMPLATES:
				return ((InternalEList<?>)getTemplates()).basicRemove(otherEnd, msgs);
		}
		return super.eInverseRemove(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case CatalogPackage.COMPONENT_TWIN__NAME:
				return getName();
			case CatalogPackage.COMPONENT_TWIN__KIND:
				return getKind();
			case CatalogPackage.COMPONENT_TWIN__TITLE:
				return getTitle();
			case CatalogPackage.COMPONENT_TWIN__DESCRIPTION:
				return getDescription();
			case CatalogPackage.COMPONENT_TWIN__JAVA_TYPE:
				return getJavaType();
			case CatalogPackage.COMPONENT_TWIN__SYNTAX:
				return getSyntax();
			case CatalogPackage.COMPONENT_TWIN__ALTERNATIVE_SYNTAX:
				return getAlternativeSyntax();
			case CatalogPackage.COMPONENT_TWIN__EXTENDS_SCHEME:
				return getExtendsScheme();
			case CatalogPackage.COMPONENT_TWIN__FIRST_VERSION:
				return getFirstVersion();
			case CatalogPackage.COMPONENT_TWIN__LABELS:
				return getLabels();
			case CatalogPackage.COMPONENT_TWIN__SUPPORT_LEVEL:
				return getSupportLevel();
			case CatalogPackage.COMPONENT_TWIN__DEPRECATED:
				return isDeprecated();
			case CatalogPackage.COMPONENT_TWIN__CONSUMER_ONLY:
				return isConsumerOnly();
			case CatalogPackage.COMPONENT_TWIN__PRODUCER_ONLY:
				return isProducerOnly();
			case CatalogPackage.COMPONENT_TWIN__REMOTE:
				return isRemote();
			case CatalogPackage.COMPONENT_TWIN__LENIENT_PROPERTIES:
				return isLenientProperties();
			case CatalogPackage.COMPONENT_TWIN__ASYNC:
				return isAsync();
			case CatalogPackage.COMPONENT_TWIN__METADATA_PATH:
				return getMetadataPath();
			case CatalogPackage.COMPONENT_TWIN__ARTIFACT:
				if (resolve) return getArtifact();
				return basicGetArtifact();
			case CatalogPackage.COMPONENT_TWIN__CAPABILITY:
				return getCapability();
			case CatalogPackage.COMPONENT_TWIN__OPTIONS:
				return getOptions();
			case CatalogPackage.COMPONENT_TWIN__HEADERS:
				return getHeaders();
			case CatalogPackage.COMPONENT_TWIN__TEMPLATES:
				return getTemplates();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case CatalogPackage.COMPONENT_TWIN__NAME:
				setName((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__KIND:
				setKind((ComponentKind)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__TITLE:
				setTitle((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__DESCRIPTION:
				setDescription((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__JAVA_TYPE:
				setJavaType((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__SYNTAX:
				setSyntax((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__ALTERNATIVE_SYNTAX:
				setAlternativeSyntax((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__EXTENDS_SCHEME:
				setExtendsScheme((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__FIRST_VERSION:
				setFirstVersion((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__LABELS:
				getLabels().clear();
				getLabels().addAll((Collection<? extends String>)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__SUPPORT_LEVEL:
				setSupportLevel((SupportLevel)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__DEPRECATED:
				setDeprecated((Boolean)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__CONSUMER_ONLY:
				setConsumerOnly((Boolean)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__PRODUCER_ONLY:
				setProducerOnly((Boolean)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__REMOTE:
				setRemote((Boolean)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__LENIENT_PROPERTIES:
				setLenientProperties((Boolean)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__ASYNC:
				setAsync((Boolean)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__METADATA_PATH:
				setMetadataPath((String)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__ARTIFACT:
				setArtifact((Artifact)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__CAPABILITY:
				setCapability((Capability)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__OPTIONS:
				getOptions().clear();
				getOptions().addAll((Collection<? extends Option>)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__HEADERS:
				getHeaders().clear();
				getHeaders().addAll((Collection<? extends Header>)newValue);
				return;
			case CatalogPackage.COMPONENT_TWIN__TEMPLATES:
				getTemplates().clear();
				getTemplates().addAll((Collection<? extends RuntimeTemplate>)newValue);
				return;
		}
		super.eSet(featureID, newValue);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eUnset(int featureID) {
		switch (featureID) {
			case CatalogPackage.COMPONENT_TWIN__NAME:
				setName(NAME_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__KIND:
				unsetKind();
				return;
			case CatalogPackage.COMPONENT_TWIN__TITLE:
				setTitle(TITLE_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__DESCRIPTION:
				setDescription(DESCRIPTION_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__JAVA_TYPE:
				setJavaType(JAVA_TYPE_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__SYNTAX:
				setSyntax(SYNTAX_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__ALTERNATIVE_SYNTAX:
				setAlternativeSyntax(ALTERNATIVE_SYNTAX_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__EXTENDS_SCHEME:
				setExtendsScheme(EXTENDS_SCHEME_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__FIRST_VERSION:
				setFirstVersion(FIRST_VERSION_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__LABELS:
				getLabels().clear();
				return;
			case CatalogPackage.COMPONENT_TWIN__SUPPORT_LEVEL:
				unsetSupportLevel();
				return;
			case CatalogPackage.COMPONENT_TWIN__DEPRECATED:
				setDeprecated(DEPRECATED_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__CONSUMER_ONLY:
				setConsumerOnly(CONSUMER_ONLY_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__PRODUCER_ONLY:
				setProducerOnly(PRODUCER_ONLY_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__REMOTE:
				setRemote(REMOTE_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__LENIENT_PROPERTIES:
				setLenientProperties(LENIENT_PROPERTIES_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__ASYNC:
				setAsync(ASYNC_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__METADATA_PATH:
				setMetadataPath(METADATA_PATH_EDEFAULT);
				return;
			case CatalogPackage.COMPONENT_TWIN__ARTIFACT:
				setArtifact((Artifact)null);
				return;
			case CatalogPackage.COMPONENT_TWIN__CAPABILITY:
				setCapability((Capability)null);
				return;
			case CatalogPackage.COMPONENT_TWIN__OPTIONS:
				getOptions().clear();
				return;
			case CatalogPackage.COMPONENT_TWIN__HEADERS:
				getHeaders().clear();
				return;
			case CatalogPackage.COMPONENT_TWIN__TEMPLATES:
				getTemplates().clear();
				return;
		}
		super.eUnset(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean eIsSet(int featureID) {
		switch (featureID) {
			case CatalogPackage.COMPONENT_TWIN__NAME:
				return NAME_EDEFAULT == null ? name != null : !NAME_EDEFAULT.equals(name);
			case CatalogPackage.COMPONENT_TWIN__KIND:
				return isSetKind();
			case CatalogPackage.COMPONENT_TWIN__TITLE:
				return TITLE_EDEFAULT == null ? title != null : !TITLE_EDEFAULT.equals(title);
			case CatalogPackage.COMPONENT_TWIN__DESCRIPTION:
				return DESCRIPTION_EDEFAULT == null ? description != null : !DESCRIPTION_EDEFAULT.equals(description);
			case CatalogPackage.COMPONENT_TWIN__JAVA_TYPE:
				return JAVA_TYPE_EDEFAULT == null ? javaType != null : !JAVA_TYPE_EDEFAULT.equals(javaType);
			case CatalogPackage.COMPONENT_TWIN__SYNTAX:
				return SYNTAX_EDEFAULT == null ? syntax != null : !SYNTAX_EDEFAULT.equals(syntax);
			case CatalogPackage.COMPONENT_TWIN__ALTERNATIVE_SYNTAX:
				return ALTERNATIVE_SYNTAX_EDEFAULT == null ? alternativeSyntax != null : !ALTERNATIVE_SYNTAX_EDEFAULT.equals(alternativeSyntax);
			case CatalogPackage.COMPONENT_TWIN__EXTENDS_SCHEME:
				return EXTENDS_SCHEME_EDEFAULT == null ? extendsScheme != null : !EXTENDS_SCHEME_EDEFAULT.equals(extendsScheme);
			case CatalogPackage.COMPONENT_TWIN__FIRST_VERSION:
				return FIRST_VERSION_EDEFAULT == null ? firstVersion != null : !FIRST_VERSION_EDEFAULT.equals(firstVersion);
			case CatalogPackage.COMPONENT_TWIN__LABELS:
				return labels != null && !labels.isEmpty();
			case CatalogPackage.COMPONENT_TWIN__SUPPORT_LEVEL:
				return isSetSupportLevel();
			case CatalogPackage.COMPONENT_TWIN__DEPRECATED:
				return deprecated != DEPRECATED_EDEFAULT;
			case CatalogPackage.COMPONENT_TWIN__CONSUMER_ONLY:
				return consumerOnly != CONSUMER_ONLY_EDEFAULT;
			case CatalogPackage.COMPONENT_TWIN__PRODUCER_ONLY:
				return producerOnly != PRODUCER_ONLY_EDEFAULT;
			case CatalogPackage.COMPONENT_TWIN__REMOTE:
				return remote != REMOTE_EDEFAULT;
			case CatalogPackage.COMPONENT_TWIN__LENIENT_PROPERTIES:
				return lenientProperties != LENIENT_PROPERTIES_EDEFAULT;
			case CatalogPackage.COMPONENT_TWIN__ASYNC:
				return async != ASYNC_EDEFAULT;
			case CatalogPackage.COMPONENT_TWIN__METADATA_PATH:
				return METADATA_PATH_EDEFAULT == null ? metadataPath != null : !METADATA_PATH_EDEFAULT.equals(metadataPath);
			case CatalogPackage.COMPONENT_TWIN__ARTIFACT:
				return artifact != null;
			case CatalogPackage.COMPONENT_TWIN__CAPABILITY:
				return capability != null;
			case CatalogPackage.COMPONENT_TWIN__OPTIONS:
				return options != null && !options.isEmpty();
			case CatalogPackage.COMPONENT_TWIN__HEADERS:
				return headers != null && !headers.isEmpty();
			case CatalogPackage.COMPONENT_TWIN__TEMPLATES:
				return templates != null && !templates.isEmpty();
		}
		return super.eIsSet(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String toString() {
		if (eIsProxy()) return super.toString();

		StringBuilder result = new StringBuilder(super.toString());
		result.append(" (name: ");
		result.append(name);
		result.append(", kind: ");
		if (kindESet) result.append(kind); else result.append("<unset>");
		result.append(", title: ");
		result.append(title);
		result.append(", description: ");
		result.append(description);
		result.append(", javaType: ");
		result.append(javaType);
		result.append(", syntax: ");
		result.append(syntax);
		result.append(", alternativeSyntax: ");
		result.append(alternativeSyntax);
		result.append(", extendsScheme: ");
		result.append(extendsScheme);
		result.append(", firstVersion: ");
		result.append(firstVersion);
		result.append(", labels: ");
		result.append(labels);
		result.append(", supportLevel: ");
		if (supportLevelESet) result.append(supportLevel); else result.append("<unset>");
		result.append(", deprecated: ");
		result.append(deprecated);
		result.append(", consumerOnly: ");
		result.append(consumerOnly);
		result.append(", producerOnly: ");
		result.append(producerOnly);
		result.append(", remote: ");
		result.append(remote);
		result.append(", lenientProperties: ");
		result.append(lenientProperties);
		result.append(", async: ");
		result.append(async);
		result.append(", metadataPath: ");
		result.append(metadataPath);
		result.append(')');
		return result.toString();
	}

} //ComponentTwinImpl
