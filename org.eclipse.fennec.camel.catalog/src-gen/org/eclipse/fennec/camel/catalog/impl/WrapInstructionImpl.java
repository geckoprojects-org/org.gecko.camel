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
import org.eclipse.emf.ecore.util.InternalEList;

import org.eclipse.fennec.camel.catalog.CatalogPackage;
import org.eclipse.fennec.camel.catalog.Entry;
import org.eclipse.fennec.camel.catalog.WrapInstruction;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Wrap Instruction</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.WrapInstructionImpl#getSource <em>Source</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.WrapInstructionImpl#getInstructions <em>Instructions</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.catalog.impl.WrapInstructionImpl#getOriginalDigest <em>Original Digest</em>}</li>
 * </ul>
 *
 * @generated
 */
public class WrapInstructionImpl extends MinimalEObjectImpl.Container implements WrapInstruction {
	/**
	 * The default value of the '{@link #getSource() <em>Source</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSource()
	 * @generated
	 * @ordered
	 */
	protected static final String SOURCE_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getSource() <em>Source</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getSource()
	 * @generated
	 * @ordered
	 */
	protected String source = SOURCE_EDEFAULT;

	/**
	 * The cached value of the '{@link #getInstructions() <em>Instructions</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getInstructions()
	 * @generated
	 * @ordered
	 */
	protected EList<Entry> instructions;

	/**
	 * The default value of the '{@link #getOriginalDigest() <em>Original Digest</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOriginalDigest()
	 * @generated
	 * @ordered
	 */
	protected static final String ORIGINAL_DIGEST_EDEFAULT = null;

	/**
	 * The cached value of the '{@link #getOriginalDigest() <em>Original Digest</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOriginalDigest()
	 * @generated
	 * @ordered
	 */
	protected String originalDigest = ORIGINAL_DIGEST_EDEFAULT;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected WrapInstructionImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return CatalogPackage.Literals.WRAP_INSTRUCTION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getSource() {
		return source;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setSource(String newSource) {
		String oldSource = source;
		source = newSource;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.WRAP_INSTRUCTION__SOURCE, oldSource, source));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Entry> getInstructions() {
		if (instructions == null) {
			instructions = new EObjectContainmentEList<Entry>(Entry.class, this, CatalogPackage.WRAP_INSTRUCTION__INSTRUCTIONS);
		}
		return instructions;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String getOriginalDigest() {
		return originalDigest;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setOriginalDigest(String newOriginalDigest) {
		String oldOriginalDigest = originalDigest;
		originalDigest = newOriginalDigest;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, CatalogPackage.WRAP_INSTRUCTION__ORIGINAL_DIGEST, oldOriginalDigest, originalDigest));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case CatalogPackage.WRAP_INSTRUCTION__INSTRUCTIONS:
				return ((InternalEList<?>)getInstructions()).basicRemove(otherEnd, msgs);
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
			case CatalogPackage.WRAP_INSTRUCTION__SOURCE:
				return getSource();
			case CatalogPackage.WRAP_INSTRUCTION__INSTRUCTIONS:
				return getInstructions();
			case CatalogPackage.WRAP_INSTRUCTION__ORIGINAL_DIGEST:
				return getOriginalDigest();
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
			case CatalogPackage.WRAP_INSTRUCTION__SOURCE:
				setSource((String)newValue);
				return;
			case CatalogPackage.WRAP_INSTRUCTION__INSTRUCTIONS:
				getInstructions().clear();
				getInstructions().addAll((Collection<? extends Entry>)newValue);
				return;
			case CatalogPackage.WRAP_INSTRUCTION__ORIGINAL_DIGEST:
				setOriginalDigest((String)newValue);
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
			case CatalogPackage.WRAP_INSTRUCTION__SOURCE:
				setSource(SOURCE_EDEFAULT);
				return;
			case CatalogPackage.WRAP_INSTRUCTION__INSTRUCTIONS:
				getInstructions().clear();
				return;
			case CatalogPackage.WRAP_INSTRUCTION__ORIGINAL_DIGEST:
				setOriginalDigest(ORIGINAL_DIGEST_EDEFAULT);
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
			case CatalogPackage.WRAP_INSTRUCTION__SOURCE:
				return SOURCE_EDEFAULT == null ? source != null : !SOURCE_EDEFAULT.equals(source);
			case CatalogPackage.WRAP_INSTRUCTION__INSTRUCTIONS:
				return instructions != null && !instructions.isEmpty();
			case CatalogPackage.WRAP_INSTRUCTION__ORIGINAL_DIGEST:
				return ORIGINAL_DIGEST_EDEFAULT == null ? originalDigest != null : !ORIGINAL_DIGEST_EDEFAULT.equals(originalDigest);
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
		result.append(" (source: ");
		result.append(source);
		result.append(", originalDigest: ");
		result.append(originalDigest);
		result.append(')');
		return result.toString();
	}

} //WrapInstructionImpl
