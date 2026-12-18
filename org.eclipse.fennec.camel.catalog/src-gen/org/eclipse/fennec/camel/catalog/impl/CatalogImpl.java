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
import java.util.Date;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;
import org.eclipse.emf.ecore.impl.MinimalEObjectImpl;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogPackage;
import org.eclipse.fennec.camel.catalog.ComponentHull;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.Repository;
import org.eclipse.fennec.camel.catalog.TargetPlatform;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Catalog</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getName <em>Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getVersion <em>Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getCamelVersion <em>Camel Version</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getGeneratedAt <em>Generated At</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getGenerator <em>Generator</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getRepositories <em>Repositories</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getArtifacts <em>Artifacts</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getComponents <em>Components</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getPlatforms <em>Platforms</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.CatalogImpl#getHulls <em>Hulls</em>}</li>
 * </ul>
 *
 * @generated
 */
public class CatalogImpl extends MinimalEObjectImpl.Container implements Catalog {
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
	 * The default value of the '{@link #getCamelVersion() <em>Camel Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCamelVersion()
	 * @generated
	 * @ordered
	 */
	protected static final String CAMEL_VERSION_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getCamelVersion() <em>Camel Version</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getCamelVersion()
	 * @generated
	 * @ordered
	 */
	protected String camelVersion = CAMEL_VERSION_EDEFAULT;

	/**
	 * The default value of the '{@link #getGeneratedAt() <em>Generated At</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getGeneratedAt()
	 * @generated
	 * @ordered
	 */
	protected static final Date GENERATED_AT_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getGeneratedAt() <em>Generated At</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getGeneratedAt()
	 * @generated
	 * @ordered
	 */
	protected Date generatedAt = GENERATED_AT_EDEFAULT;

	/**
	 * The default value of the '{@link #getGenerator() <em>Generator</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getGenerator()
	 * @generated
	 * @ordered
	 */
	protected static final String GENERATOR_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getGenerator() <em>Generator</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getGenerator()
	 * @generated
	 * @ordered
	 */
	protected String generator = GENERATOR_EDEFAULT;

	/**
	 * The cached value of the '{@link #getRepositories() <em>Repositories</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getRepositories()
	 * @generated
	 * @ordered
	 */
	protected EList<Repository> repositories;

	/**
	 * The cached value of the '{@link #getArtifacts() <em>Artifacts</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getArtifacts()
	 * @generated
	 * @ordered
	 */
	protected EList<Artifact> artifacts;

	/**
	 * The cached value of the '{@link #getComponents() <em>Components</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getComponents()
	 * @generated
	 * @ordered
	 */
	protected EList<ComponentTwin> components;

	/**
	 * The cached value of the '{@link #getPlatforms() <em>Platforms</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getPlatforms()
	 * @generated
	 * @ordered
	 */
	protected EList<TargetPlatform> platforms;

	/**
	 * The cached value of the '{@link #getHulls() <em>Hulls</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getHulls()
	 * @generated
	 * @ordered
	 */
	protected EList<ComponentHull> hulls;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected CatalogImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return CatalogPackage.Literals.CATALOG;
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
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.CATALOG__NAME, oldName, name));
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
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.CATALOG__VERSION, oldVersion, version));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getCamelVersion() {
		return camelVersion;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setCamelVersion(String newCamelVersion) {
		String oldCamelVersion = camelVersion;
		camelVersion = newCamelVersion;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.CATALOG__CAMEL_VERSION, oldCamelVersion, camelVersion));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Date getGeneratedAt() {
		return generatedAt;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setGeneratedAt(Date newGeneratedAt) {
		Date oldGeneratedAt = generatedAt;
		generatedAt = newGeneratedAt;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.CATALOG__GENERATED_AT, oldGeneratedAt, generatedAt));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getGenerator() {
		return generator;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setGenerator(String newGenerator) {
		String oldGenerator = generator;
		generator = newGenerator;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.CATALOG__GENERATOR, oldGenerator, generator));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Repository> getRepositories() {
		if (repositories == null) {
			repositories = new EObjectContainmentEList<Repository>(Repository.class, this, CatalogPackage.CATALOG__REPOSITORIES);
		}
		return repositories;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Artifact> getArtifacts() {
		if (artifacts == null) {
			artifacts = new EObjectContainmentEList<Artifact>(Artifact.class, this, CatalogPackage.CATALOG__ARTIFACTS);
		}
		return artifacts;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ComponentTwin> getComponents() {
		if (components == null) {
			components = new EObjectContainmentEList<ComponentTwin>(ComponentTwin.class, this, CatalogPackage.CATALOG__COMPONENTS);
		}
		return components;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<TargetPlatform> getPlatforms() {
		if (platforms == null) {
			platforms = new EObjectContainmentEList<TargetPlatform>(TargetPlatform.class, this, CatalogPackage.CATALOG__PLATFORMS);
		}
		return platforms;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<ComponentHull> getHulls() {
		if (hulls == null) {
			hulls = new EObjectContainmentEList<ComponentHull>(ComponentHull.class, this, CatalogPackage.CATALOG__HULLS);
		}
		return hulls;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case CatalogPackage.CATALOG__REPOSITORIES:
				return ((InternalEList<?>)getRepositories()).basicRemove(otherEnd, msgs);
			case CatalogPackage.CATALOG__ARTIFACTS:
				return ((InternalEList<?>)getArtifacts()).basicRemove(otherEnd, msgs);
			case CatalogPackage.CATALOG__COMPONENTS:
				return ((InternalEList<?>)getComponents()).basicRemove(otherEnd, msgs);
			case CatalogPackage.CATALOG__PLATFORMS:
				return ((InternalEList<?>)getPlatforms()).basicRemove(otherEnd, msgs);
			case CatalogPackage.CATALOG__HULLS:
				return ((InternalEList<?>)getHulls()).basicRemove(otherEnd, msgs);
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
			case CatalogPackage.CATALOG__NAME:
				return getName();
			case CatalogPackage.CATALOG__VERSION:
				return getVersion();
			case CatalogPackage.CATALOG__CAMEL_VERSION:
				return getCamelVersion();
			case CatalogPackage.CATALOG__GENERATED_AT:
				return getGeneratedAt();
			case CatalogPackage.CATALOG__GENERATOR:
				return getGenerator();
			case CatalogPackage.CATALOG__REPOSITORIES:
				return getRepositories();
			case CatalogPackage.CATALOG__ARTIFACTS:
				return getArtifacts();
			case CatalogPackage.CATALOG__COMPONENTS:
				return getComponents();
			case CatalogPackage.CATALOG__PLATFORMS:
				return getPlatforms();
			case CatalogPackage.CATALOG__HULLS:
				return getHulls();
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
			case CatalogPackage.CATALOG__NAME:
				setName((String)newValue);
				return;
			case CatalogPackage.CATALOG__VERSION:
				setVersion((String)newValue);
				return;
			case CatalogPackage.CATALOG__CAMEL_VERSION:
				setCamelVersion((String)newValue);
				return;
			case CatalogPackage.CATALOG__GENERATED_AT:
				setGeneratedAt((Date)newValue);
				return;
			case CatalogPackage.CATALOG__GENERATOR:
				setGenerator((String)newValue);
				return;
			case CatalogPackage.CATALOG__REPOSITORIES:
				getRepositories().clear();
				getRepositories().addAll((Collection<? extends Repository>)newValue);
				return;
			case CatalogPackage.CATALOG__ARTIFACTS:
				getArtifacts().clear();
				getArtifacts().addAll((Collection<? extends Artifact>)newValue);
				return;
			case CatalogPackage.CATALOG__COMPONENTS:
				getComponents().clear();
				getComponents().addAll((Collection<? extends ComponentTwin>)newValue);
				return;
			case CatalogPackage.CATALOG__PLATFORMS:
				getPlatforms().clear();
				getPlatforms().addAll((Collection<? extends TargetPlatform>)newValue);
				return;
			case CatalogPackage.CATALOG__HULLS:
				getHulls().clear();
				getHulls().addAll((Collection<? extends ComponentHull>)newValue);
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
			case CatalogPackage.CATALOG__NAME:
				setName(NAME_EDEFAULT);
				return;
			case CatalogPackage.CATALOG__VERSION:
				setVersion(VERSION_EDEFAULT);
				return;
			case CatalogPackage.CATALOG__CAMEL_VERSION:
				setCamelVersion(CAMEL_VERSION_EDEFAULT);
				return;
			case CatalogPackage.CATALOG__GENERATED_AT:
				setGeneratedAt(GENERATED_AT_EDEFAULT);
				return;
			case CatalogPackage.CATALOG__GENERATOR:
				setGenerator(GENERATOR_EDEFAULT);
				return;
			case CatalogPackage.CATALOG__REPOSITORIES:
				getRepositories().clear();
				return;
			case CatalogPackage.CATALOG__ARTIFACTS:
				getArtifacts().clear();
				return;
			case CatalogPackage.CATALOG__COMPONENTS:
				getComponents().clear();
				return;
			case CatalogPackage.CATALOG__PLATFORMS:
				getPlatforms().clear();
				return;
			case CatalogPackage.CATALOG__HULLS:
				getHulls().clear();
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
			case CatalogPackage.CATALOG__NAME:
				return NAME_EDEFAULT == null ? name != null : !NAME_EDEFAULT.equals(name);
			case CatalogPackage.CATALOG__VERSION:
				return VERSION_EDEFAULT == null ? version != null : !VERSION_EDEFAULT.equals(version);
			case CatalogPackage.CATALOG__CAMEL_VERSION:
				return CAMEL_VERSION_EDEFAULT == null ? camelVersion != null : !CAMEL_VERSION_EDEFAULT.equals(camelVersion);
			case CatalogPackage.CATALOG__GENERATED_AT:
				return GENERATED_AT_EDEFAULT == null ? generatedAt != null : !GENERATED_AT_EDEFAULT.equals(generatedAt);
			case CatalogPackage.CATALOG__GENERATOR:
				return GENERATOR_EDEFAULT == null ? generator != null : !GENERATOR_EDEFAULT.equals(generator);
			case CatalogPackage.CATALOG__REPOSITORIES:
				return repositories != null && !repositories.isEmpty();
			case CatalogPackage.CATALOG__ARTIFACTS:
				return artifacts != null && !artifacts.isEmpty();
			case CatalogPackage.CATALOG__COMPONENTS:
				return components != null && !components.isEmpty();
			case CatalogPackage.CATALOG__PLATFORMS:
				return platforms != null && !platforms.isEmpty();
			case CatalogPackage.CATALOG__HULLS:
				return hulls != null && !hulls.isEmpty();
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
		result.append(", version: ");
		result.append(version);
		result.append(", camelVersion: ");
		result.append(camelVersion);
		result.append(", generatedAt: ");
		result.append(generatedAt);
		result.append(", generator: ");
		result.append(generator);
		result.append(')');
		return result.toString();
	}

} //CatalogImpl
