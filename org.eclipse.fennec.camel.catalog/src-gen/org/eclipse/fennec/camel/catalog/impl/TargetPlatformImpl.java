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

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.EObjectResolvingEList;
import org.eclipse.emf.ecore.util.InternalEList;

import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Capability;
import org.eclipse.fennec.camel.catalog.CatalogPackage;
import org.eclipse.fennec.camel.catalog.TargetPlatform;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Target Platform</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl#getName <em>Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl#getFramework <em>Framework</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl#getExecutionEnvironment <em>Execution Environment</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl#getSystemCapabilities <em>System Capabilities</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.TargetPlatformImpl#getBaseFeature <em>Base Feature</em>}</li>
 * </ul>
 *
 * @generated
 */
public class TargetPlatformImpl extends MinimalEObjectImpl.Container implements TargetPlatform {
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
	 * The default value of the '{@link #getFramework() <em>Framework</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFramework()
	 * @generated
	 * @ordered
	 */
	protected static final String FRAMEWORK_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getFramework() <em>Framework</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getFramework()
	 * @generated
	 * @ordered
	 */
	protected String framework = FRAMEWORK_EDEFAULT;

	/**
	 * The default value of the '{@link #getExecutionEnvironment() <em>Execution Environment</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getExecutionEnvironment()
	 * @generated
	 * @ordered
	 */
	protected static final String EXECUTION_ENVIRONMENT_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getExecutionEnvironment() <em>Execution Environment</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getExecutionEnvironment()
	 * @generated
	 * @ordered
	 */
	protected String executionEnvironment = EXECUTION_ENVIRONMENT_EDEFAULT;

	/**
	 * The cached value of the '{@link #getSystemCapabilities() <em>System Capabilities</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSystemCapabilities()
	 * @generated
	 * @ordered
	 */
	protected EList<Capability> systemCapabilities;

	/**
	 * The cached value of the '{@link #getBaseFeature() <em>Base Feature</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getBaseFeature()
	 * @generated
	 * @ordered
	 */
	protected EList<Artifact> baseFeature;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected TargetPlatformImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return CatalogPackage.Literals.TARGET_PLATFORM;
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
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.TARGET_PLATFORM__NAME, oldName, name));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getFramework() {
		return framework;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setFramework(String newFramework) {
		String oldFramework = framework;
		framework = newFramework;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.TARGET_PLATFORM__FRAMEWORK, oldFramework, framework));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getExecutionEnvironment() {
		return executionEnvironment;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setExecutionEnvironment(String newExecutionEnvironment) {
		String oldExecutionEnvironment = executionEnvironment;
		executionEnvironment = newExecutionEnvironment;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.TARGET_PLATFORM__EXECUTION_ENVIRONMENT, oldExecutionEnvironment, executionEnvironment));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Capability> getSystemCapabilities() {
		if (systemCapabilities == null) {
			systemCapabilities = new EObjectContainmentEList<Capability>(Capability.class, this, CatalogPackage.TARGET_PLATFORM__SYSTEM_CAPABILITIES);
		}
		return systemCapabilities;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Artifact> getBaseFeature() {
		if (baseFeature == null) {
			baseFeature = new EObjectResolvingEList<Artifact>(Artifact.class, this, CatalogPackage.TARGET_PLATFORM__BASE_FEATURE);
		}
		return baseFeature;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case CatalogPackage.TARGET_PLATFORM__SYSTEM_CAPABILITIES:
				return ((InternalEList<?>)getSystemCapabilities()).basicRemove(otherEnd, msgs);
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
			case CatalogPackage.TARGET_PLATFORM__NAME:
				return getName();
			case CatalogPackage.TARGET_PLATFORM__FRAMEWORK:
				return getFramework();
			case CatalogPackage.TARGET_PLATFORM__EXECUTION_ENVIRONMENT:
				return getExecutionEnvironment();
			case CatalogPackage.TARGET_PLATFORM__SYSTEM_CAPABILITIES:
				return getSystemCapabilities();
			case CatalogPackage.TARGET_PLATFORM__BASE_FEATURE:
				return getBaseFeature();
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
			case CatalogPackage.TARGET_PLATFORM__NAME:
				setName((String)newValue);
				return;
			case CatalogPackage.TARGET_PLATFORM__FRAMEWORK:
				setFramework((String)newValue);
				return;
			case CatalogPackage.TARGET_PLATFORM__EXECUTION_ENVIRONMENT:
				setExecutionEnvironment((String)newValue);
				return;
			case CatalogPackage.TARGET_PLATFORM__SYSTEM_CAPABILITIES:
				getSystemCapabilities().clear();
				getSystemCapabilities().addAll((Collection<? extends Capability>)newValue);
				return;
			case CatalogPackage.TARGET_PLATFORM__BASE_FEATURE:
				getBaseFeature().clear();
				getBaseFeature().addAll((Collection<? extends Artifact>)newValue);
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
			case CatalogPackage.TARGET_PLATFORM__NAME:
				setName(NAME_EDEFAULT);
				return;
			case CatalogPackage.TARGET_PLATFORM__FRAMEWORK:
				setFramework(FRAMEWORK_EDEFAULT);
				return;
			case CatalogPackage.TARGET_PLATFORM__EXECUTION_ENVIRONMENT:
				setExecutionEnvironment(EXECUTION_ENVIRONMENT_EDEFAULT);
				return;
			case CatalogPackage.TARGET_PLATFORM__SYSTEM_CAPABILITIES:
				getSystemCapabilities().clear();
				return;
			case CatalogPackage.TARGET_PLATFORM__BASE_FEATURE:
				getBaseFeature().clear();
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
			case CatalogPackage.TARGET_PLATFORM__NAME:
				return NAME_EDEFAULT == null ? name != null : !NAME_EDEFAULT.equals(name);
			case CatalogPackage.TARGET_PLATFORM__FRAMEWORK:
				return FRAMEWORK_EDEFAULT == null ? framework != null : !FRAMEWORK_EDEFAULT.equals(framework);
			case CatalogPackage.TARGET_PLATFORM__EXECUTION_ENVIRONMENT:
				return EXECUTION_ENVIRONMENT_EDEFAULT == null ? executionEnvironment != null : !EXECUTION_ENVIRONMENT_EDEFAULT.equals(executionEnvironment);
			case CatalogPackage.TARGET_PLATFORM__SYSTEM_CAPABILITIES:
				return systemCapabilities != null && !systemCapabilities.isEmpty();
			case CatalogPackage.TARGET_PLATFORM__BASE_FEATURE:
				return baseFeature != null && !baseFeature.isEmpty();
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
		result.append(", framework: ");
		result.append(framework);
		result.append(", executionEnvironment: ");
		result.append(executionEnvironment);
		result.append(')');
		return result.toString();
	}

} //TargetPlatformImpl
