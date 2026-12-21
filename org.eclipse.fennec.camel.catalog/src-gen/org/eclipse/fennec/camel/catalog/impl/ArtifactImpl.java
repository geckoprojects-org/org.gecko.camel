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

import org.eclipse.emf.ecore.util.EObjectContainmentWithInverseEList;
import org.eclipse.emf.ecore.util.EObjectResolvingEList;
import org.eclipse.emf.ecore.util.InternalEList;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.ArtifactOrigin;
import org.eclipse.fennec.camel.catalog.Capability;
import org.eclipse.fennec.camel.catalog.CatalogPackage;
import org.eclipse.fennec.camel.catalog.Repository;
import org.eclipse.fennec.camel.catalog.Requirement;
import org.eclipse.fennec.camel.catalog.WrapInstruction;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Artifact</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getGroupId <em>Group Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getArtifactId <em>Artifact Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getVersion <em>Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getClassifier <em>Classifier</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getType <em>Type</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getDigest <em>Digest</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getDigestAlgorithm <em>Digest Algorithm</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getRepository <em>Repository</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getLocation <em>Location</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getBsn <em>Bsn</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getBundleVersion <em>Bundle Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getOrigin <em>Origin</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getWrap <em>Wrap</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getCapabilities <em>Capabilities</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getRequirements <em>Requirements</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.ArtifactImpl#getCompanions <em>Companions</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ArtifactImpl extends MinimalEObjectImpl.Container implements Artifact {
	/**
	 * The default value of the '{@link #getGroupId() <em>Group Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getGroupId()
	 * @generated
	 * @ordered
	 */
	protected static final String GROUP_ID_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getGroupId() <em>Group Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getGroupId()
	 * @generated
	 * @ordered
	 */
	protected String groupId = GROUP_ID_EDEFAULT;

	/**
	 * The default value of the '{@link #getArtifactId() <em>Artifact Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getArtifactId()
	 * @generated
	 * @ordered
	 */
	protected static final String ARTIFACT_ID_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getArtifactId() <em>Artifact Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getArtifactId()
	 * @generated
	 * @ordered
	 */
	protected String artifactId = ARTIFACT_ID_EDEFAULT;

	/**
	 * The default value of the '{@link #getVersion() <em>Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getVersion()
	 * @generated
	 * @ordered
	 */
	protected static final String VERSION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getVersion() <em>Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getVersion()
	 * @generated
	 * @ordered
	 */
	protected String version = VERSION_EDEFAULT;

	/**
	 * The default value of the '{@link #getClassifier() <em>Classifier</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getClassifier()
	 * @generated
	 * @ordered
	 */
	protected static final String CLASSIFIER_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getClassifier() <em>Classifier</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getClassifier()
	 * @generated
	 * @ordered
	 */
	protected String classifier = CLASSIFIER_EDEFAULT;

	/**
	 * The default value of the '{@link #getType() <em>Type</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getType()
	 * @generated
	 * @ordered
	 */
	protected static final String TYPE_EDEFAULT = "jar";

	/**
	 * The cached value of the '{@link #getType() <em>Type</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getType()
	 * @generated
	 * @ordered
	 */
	protected String type = TYPE_EDEFAULT;

	/**
	 * The default value of the '{@link #getDigest() <em>Digest</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDigest()
	 * @generated
	 * @ordered
	 */
	protected static final String DIGEST_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getDigest() <em>Digest</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDigest()
	 * @generated
	 * @ordered
	 */
	protected String digest = DIGEST_EDEFAULT;

	/**
	 * The default value of the '{@link #getDigestAlgorithm() <em>Digest Algorithm</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDigestAlgorithm()
	 * @generated
	 * @ordered
	 */
	protected static final String DIGEST_ALGORITHM_EDEFAULT = "SHA-256";

	/**
	 * The cached value of the '{@link #getDigestAlgorithm() <em>Digest Algorithm</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDigestAlgorithm()
	 * @generated
	 * @ordered
	 */
	protected String digestAlgorithm = DIGEST_ALGORITHM_EDEFAULT;

	/**
	 * The cached value of the '{@link #getRepository() <em>Repository</em>}' reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getRepository()
	 * @generated
	 * @ordered
	 */
	protected Repository repository;

	/**
	 * The default value of the '{@link #getLocation() <em>Location</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getLocation()
	 * @generated
	 * @ordered
	 */
	protected static final String LOCATION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getLocation() <em>Location</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getLocation()
	 * @generated
	 * @ordered
	 */
	protected String location = LOCATION_EDEFAULT;

	/**
	 * The default value of the '{@link #getBsn() <em>Bsn</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getBsn()
	 * @generated
	 * @ordered
	 */
	protected static final String BSN_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getBsn() <em>Bsn</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getBsn()
	 * @generated
	 * @ordered
	 */
	protected String bsn = BSN_EDEFAULT;

	/**
	 * The default value of the '{@link #getBundleVersion() <em>Bundle Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getBundleVersion()
	 * @generated
	 * @ordered
	 */
	protected static final String BUNDLE_VERSION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getBundleVersion() <em>Bundle Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getBundleVersion()
	 * @generated
	 * @ordered
	 */
	protected String bundleVersion = BUNDLE_VERSION_EDEFAULT;

	/**
	 * The default value of the '{@link #getOrigin() <em>Origin</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOrigin()
	 * @generated
	 * @ordered
	 */
	protected static final ArtifactOrigin ORIGIN_EDEFAULT = ArtifactOrigin.BUNDLE;

	/**
	 * The cached value of the '{@link #getOrigin() <em>Origin</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOrigin()
	 * @generated
	 * @ordered
	 */
	protected ArtifactOrigin origin = ORIGIN_EDEFAULT;

	/**
	 * This is true if the Origin attribute has been set.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	protected boolean originESet;

	/**
	 * The cached value of the '{@link #getWrap() <em>Wrap</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getWrap()
	 * @generated
	 * @ordered
	 */
	protected WrapInstruction wrap;

	/**
	 * The cached value of the '{@link #getCapabilities() <em>Capabilities</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCapabilities()
	 * @generated
	 * @ordered
	 */
	protected EList<Capability> capabilities;

	/**
	 * The cached value of the '{@link #getRequirements() <em>Requirements</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getRequirements()
	 * @generated
	 * @ordered
	 */
	protected EList<Requirement> requirements;

	/**
	 * The cached value of the '{@link #getCompanions() <em>Companions</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCompanions()
	 * @generated
	 * @ordered
	 */
	protected EList<Artifact> companions;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ArtifactImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return CatalogPackage.Literals.ARTIFACT;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getGroupId() {
		return groupId;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setGroupId(String newGroupId) {
		String oldGroupId = groupId;
		groupId = newGroupId;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__GROUP_ID, oldGroupId, groupId));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getArtifactId() {
		return artifactId;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setArtifactId(String newArtifactId) {
		String oldArtifactId = artifactId;
		artifactId = newArtifactId;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__ARTIFACT_ID, oldArtifactId, artifactId));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getVersion() {
		return version;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setVersion(String newVersion) {
		String oldVersion = version;
		version = newVersion;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__VERSION, oldVersion, version));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getClassifier() {
		return classifier;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setClassifier(String newClassifier) {
		String oldClassifier = classifier;
		classifier = newClassifier;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__CLASSIFIER, oldClassifier, classifier));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getType() {
		return type;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setType(String newType) {
		String oldType = type;
		type = newType;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__TYPE, oldType, type));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getDigest() {
		return digest;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setDigest(String newDigest) {
		String oldDigest = digest;
		digest = newDigest;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__DIGEST, oldDigest, digest));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getDigestAlgorithm() {
		return digestAlgorithm;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setDigestAlgorithm(String newDigestAlgorithm) {
		String oldDigestAlgorithm = digestAlgorithm;
		digestAlgorithm = newDigestAlgorithm;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__DIGEST_ALGORITHM, oldDigestAlgorithm, digestAlgorithm));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Repository getRepository() {
		if (repository != null && repository.eIsProxy()) {
			InternalEObject oldRepository = (InternalEObject)repository;
			repository = (Repository)eResolveProxy(oldRepository);
			if (repository != oldRepository) {
				if (eNotificationRequired())
					eNotify(new ENotificationImpl(this, Notification.RESOLVE, CatalogPackage.ARTIFACT__REPOSITORY, oldRepository, repository));
			}
		}
		return repository;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public Repository basicGetRepository() {
		return repository;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setRepository(Repository newRepository) {
		Repository oldRepository = repository;
		repository = newRepository;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__REPOSITORY, oldRepository, repository));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getLocation() {
		return location;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setLocation(String newLocation) {
		String oldLocation = location;
		location = newLocation;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__LOCATION, oldLocation, location));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getBsn() {
		return bsn;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setBsn(String newBsn) {
		String oldBsn = bsn;
		bsn = newBsn;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__BSN, oldBsn, bsn));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getBundleVersion() {
		return bundleVersion;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setBundleVersion(String newBundleVersion) {
		String oldBundleVersion = bundleVersion;
		bundleVersion = newBundleVersion;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__BUNDLE_VERSION, oldBundleVersion, bundleVersion));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public ArtifactOrigin getOrigin() {
		return origin;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setOrigin(ArtifactOrigin newOrigin) {
		ArtifactOrigin oldOrigin = origin;
		origin = newOrigin == null ? ORIGIN_EDEFAULT : newOrigin;
		boolean oldOriginESet = originESet;
		originESet = true;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__ORIGIN, oldOrigin, origin, !oldOriginESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void unsetOrigin() {
		ArtifactOrigin oldOrigin = origin;
		boolean oldOriginESet = originESet;
		origin = ORIGIN_EDEFAULT;
		originESet = false;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.UNSET, CatalogPackage.ARTIFACT__ORIGIN, oldOrigin, ORIGIN_EDEFAULT, oldOriginESet));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean isSetOrigin() {
		return originESet;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public WrapInstruction getWrap() {
		return wrap;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetWrap(WrapInstruction newWrap, NotificationChain msgs) {
		WrapInstruction oldWrap = wrap;
		wrap = newWrap;
		if (eNotificationRequired()) {
			ENotificationImpl notification = new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__WRAP, oldWrap, newWrap);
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
	public void setWrap(WrapInstruction newWrap) {
		if (newWrap != wrap) {
			NotificationChain msgs = null;
			if (wrap != null)
				msgs = ((InternalEObject)wrap).eInverseRemove(this, EOPPOSITE_FEATURE_BASE - CatalogPackage.ARTIFACT__WRAP, null, msgs);
			if (newWrap != null)
				msgs = ((InternalEObject)newWrap).eInverseAdd(this, EOPPOSITE_FEATURE_BASE - CatalogPackage.ARTIFACT__WRAP, null, msgs);
			msgs = basicSetWrap(newWrap, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.ARTIFACT__WRAP, newWrap, newWrap));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Capability> getCapabilities() {
		if (capabilities == null) {
			capabilities = new EObjectContainmentWithInverseEList<Capability>(Capability.class, this, CatalogPackage.ARTIFACT__CAPABILITIES, CatalogPackage.CAPABILITY__RESOURCE);
		}
		return capabilities;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Requirement> getRequirements() {
		if (requirements == null) {
			requirements = new EObjectContainmentWithInverseEList<Requirement>(Requirement.class, this, CatalogPackage.ARTIFACT__REQUIREMENTS, CatalogPackage.REQUIREMENT__RESOURCE);
		}
		return requirements;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Artifact> getCompanions() {
		if (companions == null) {
			companions = new EObjectResolvingEList<Artifact>(Artifact.class, this, CatalogPackage.ARTIFACT__COMPANIONS);
		}
		return companions;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public NotificationChain eInverseAdd(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case CatalogPackage.ARTIFACT__CAPABILITIES:
				return ((InternalEList<InternalEObject>)(InternalEList<?>)getCapabilities()).basicAdd(otherEnd, msgs);
			case CatalogPackage.ARTIFACT__REQUIREMENTS:
				return ((InternalEList<InternalEObject>)(InternalEList<?>)getRequirements()).basicAdd(otherEnd, msgs);
		}
		return super.eInverseAdd(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case CatalogPackage.ARTIFACT__WRAP:
				return basicSetWrap(null, msgs);
			case CatalogPackage.ARTIFACT__CAPABILITIES:
				return ((InternalEList<?>)getCapabilities()).basicRemove(otherEnd, msgs);
			case CatalogPackage.ARTIFACT__REQUIREMENTS:
				return ((InternalEList<?>)getRequirements()).basicRemove(otherEnd, msgs);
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
			case CatalogPackage.ARTIFACT__GROUP_ID:
				return getGroupId();
			case CatalogPackage.ARTIFACT__ARTIFACT_ID:
				return getArtifactId();
			case CatalogPackage.ARTIFACT__VERSION:
				return getVersion();
			case CatalogPackage.ARTIFACT__CLASSIFIER:
				return getClassifier();
			case CatalogPackage.ARTIFACT__TYPE:
				return getType();
			case CatalogPackage.ARTIFACT__DIGEST:
				return getDigest();
			case CatalogPackage.ARTIFACT__DIGEST_ALGORITHM:
				return getDigestAlgorithm();
			case CatalogPackage.ARTIFACT__REPOSITORY:
				if (resolve) return getRepository();
				return basicGetRepository();
			case CatalogPackage.ARTIFACT__LOCATION:
				return getLocation();
			case CatalogPackage.ARTIFACT__BSN:
				return getBsn();
			case CatalogPackage.ARTIFACT__BUNDLE_VERSION:
				return getBundleVersion();
			case CatalogPackage.ARTIFACT__ORIGIN:
				return getOrigin();
			case CatalogPackage.ARTIFACT__WRAP:
				return getWrap();
			case CatalogPackage.ARTIFACT__CAPABILITIES:
				return getCapabilities();
			case CatalogPackage.ARTIFACT__REQUIREMENTS:
				return getRequirements();
			case CatalogPackage.ARTIFACT__COMPANIONS:
				return getCompanions();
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
			case CatalogPackage.ARTIFACT__GROUP_ID:
				setGroupId((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__ARTIFACT_ID:
				setArtifactId((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__VERSION:
				setVersion((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__CLASSIFIER:
				setClassifier((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__TYPE:
				setType((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__DIGEST:
				setDigest((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__DIGEST_ALGORITHM:
				setDigestAlgorithm((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__REPOSITORY:
				setRepository((Repository)newValue);
				return;
			case CatalogPackage.ARTIFACT__LOCATION:
				setLocation((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__BSN:
				setBsn((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__BUNDLE_VERSION:
				setBundleVersion((String)newValue);
				return;
			case CatalogPackage.ARTIFACT__ORIGIN:
				setOrigin((ArtifactOrigin)newValue);
				return;
			case CatalogPackage.ARTIFACT__WRAP:
				setWrap((WrapInstruction)newValue);
				return;
			case CatalogPackage.ARTIFACT__CAPABILITIES:
				getCapabilities().clear();
				getCapabilities().addAll((Collection<? extends Capability>)newValue);
				return;
			case CatalogPackage.ARTIFACT__REQUIREMENTS:
				getRequirements().clear();
				getRequirements().addAll((Collection<? extends Requirement>)newValue);
				return;
			case CatalogPackage.ARTIFACT__COMPANIONS:
				getCompanions().clear();
				getCompanions().addAll((Collection<? extends Artifact>)newValue);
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
			case CatalogPackage.ARTIFACT__GROUP_ID:
				setGroupId(GROUP_ID_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__ARTIFACT_ID:
				setArtifactId(ARTIFACT_ID_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__VERSION:
				setVersion(VERSION_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__CLASSIFIER:
				setClassifier(CLASSIFIER_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__TYPE:
				setType(TYPE_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__DIGEST:
				setDigest(DIGEST_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__DIGEST_ALGORITHM:
				setDigestAlgorithm(DIGEST_ALGORITHM_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__REPOSITORY:
				setRepository((Repository)null);
				return;
			case CatalogPackage.ARTIFACT__LOCATION:
				setLocation(LOCATION_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__BSN:
				setBsn(BSN_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__BUNDLE_VERSION:
				setBundleVersion(BUNDLE_VERSION_EDEFAULT);
				return;
			case CatalogPackage.ARTIFACT__ORIGIN:
				unsetOrigin();
				return;
			case CatalogPackage.ARTIFACT__WRAP:
				setWrap((WrapInstruction)null);
				return;
			case CatalogPackage.ARTIFACT__CAPABILITIES:
				getCapabilities().clear();
				return;
			case CatalogPackage.ARTIFACT__REQUIREMENTS:
				getRequirements().clear();
				return;
			case CatalogPackage.ARTIFACT__COMPANIONS:
				getCompanions().clear();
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
			case CatalogPackage.ARTIFACT__GROUP_ID:
				return GROUP_ID_EDEFAULT == null ? groupId != null : !GROUP_ID_EDEFAULT.equals(groupId);
			case CatalogPackage.ARTIFACT__ARTIFACT_ID:
				return ARTIFACT_ID_EDEFAULT == null ? artifactId != null : !ARTIFACT_ID_EDEFAULT.equals(artifactId);
			case CatalogPackage.ARTIFACT__VERSION:
				return VERSION_EDEFAULT == null ? version != null : !VERSION_EDEFAULT.equals(version);
			case CatalogPackage.ARTIFACT__CLASSIFIER:
				return CLASSIFIER_EDEFAULT == null ? classifier != null : !CLASSIFIER_EDEFAULT.equals(classifier);
			case CatalogPackage.ARTIFACT__TYPE:
				return TYPE_EDEFAULT == null ? type != null : !TYPE_EDEFAULT.equals(type);
			case CatalogPackage.ARTIFACT__DIGEST:
				return DIGEST_EDEFAULT == null ? digest != null : !DIGEST_EDEFAULT.equals(digest);
			case CatalogPackage.ARTIFACT__DIGEST_ALGORITHM:
				return DIGEST_ALGORITHM_EDEFAULT == null ? digestAlgorithm != null : !DIGEST_ALGORITHM_EDEFAULT.equals(digestAlgorithm);
			case CatalogPackage.ARTIFACT__REPOSITORY:
				return repository != null;
			case CatalogPackage.ARTIFACT__LOCATION:
				return LOCATION_EDEFAULT == null ? location != null : !LOCATION_EDEFAULT.equals(location);
			case CatalogPackage.ARTIFACT__BSN:
				return BSN_EDEFAULT == null ? bsn != null : !BSN_EDEFAULT.equals(bsn);
			case CatalogPackage.ARTIFACT__BUNDLE_VERSION:
				return BUNDLE_VERSION_EDEFAULT == null ? bundleVersion != null : !BUNDLE_VERSION_EDEFAULT.equals(bundleVersion);
			case CatalogPackage.ARTIFACT__ORIGIN:
				return isSetOrigin();
			case CatalogPackage.ARTIFACT__WRAP:
				return wrap != null;
			case CatalogPackage.ARTIFACT__CAPABILITIES:
				return capabilities != null && !capabilities.isEmpty();
			case CatalogPackage.ARTIFACT__REQUIREMENTS:
				return requirements != null && !requirements.isEmpty();
			case CatalogPackage.ARTIFACT__COMPANIONS:
				return companions != null && !companions.isEmpty();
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
		result.append(" (groupId: ");
		result.append(groupId);
		result.append(", artifactId: ");
		result.append(artifactId);
		result.append(", version: ");
		result.append(version);
		result.append(", classifier: ");
		result.append(classifier);
		result.append(", type: ");
		result.append(type);
		result.append(", digest: ");
		result.append(digest);
		result.append(", digestAlgorithm: ");
		result.append(digestAlgorithm);
		result.append(", location: ");
		result.append(location);
		result.append(", bsn: ");
		result.append(bsn);
		result.append(", bundleVersion: ");
		result.append(bundleVersion);
		result.append(", origin: ");
		if (originESet) result.append(origin); else result.append("<unset>");
		result.append(')');
		return result.toString();
	}

} //ArtifactImpl
