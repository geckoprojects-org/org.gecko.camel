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
package org.eclipse.fennec.camel.flow.impl;

import java.util.Collection;

import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

import org.eclipse.fennec.camel.flow.Choice;
import org.eclipse.fennec.camel.flow.FlowPackage;
import org.eclipse.fennec.camel.flow.Step;
import org.eclipse.fennec.camel.flow.When;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Choice</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.camel.flow.impl.ChoiceImpl#getWhens <em>Whens</em>}</li>
 *   <li>{@link org.eclipse.fennec.camel.flow.impl.ChoiceImpl#getOtherwise <em>Otherwise</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ChoiceImpl extends StepImpl implements Choice {
	/**
	 * The cached value of the '{@link #getWhens() <em>Whens</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getWhens()
	 * @generated
	 * @ordered
	 */
	protected EList<When> whens;

	/**
	 * The cached value of the '{@link #getOtherwise() <em>Otherwise</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getOtherwise()
	 * @generated
	 * @ordered
	 */
	protected EList<Step> otherwise;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ChoiceImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return FlowPackage.Literals.CHOICE;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<When> getWhens() {
		if (whens == null) {
			whens = new EObjectContainmentEList<When>(When.class, this, FlowPackage.CHOICE__WHENS);
		}
		return whens;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Step> getOtherwise() {
		if (otherwise == null) {
			otherwise = new EObjectContainmentEList<Step>(Step.class, this, FlowPackage.CHOICE__OTHERWISE);
		}
		return otherwise;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case FlowPackage.CHOICE__WHENS:
				return ((InternalEList<?>)getWhens()).basicRemove(otherEnd, msgs);
			case FlowPackage.CHOICE__OTHERWISE:
				return ((InternalEList<?>)getOtherwise()).basicRemove(otherEnd, msgs);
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
			case FlowPackage.CHOICE__WHENS:
				return getWhens();
			case FlowPackage.CHOICE__OTHERWISE:
				return getOtherwise();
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
			case FlowPackage.CHOICE__WHENS:
				getWhens().clear();
				getWhens().addAll((Collection<? extends When>)newValue);
				return;
			case FlowPackage.CHOICE__OTHERWISE:
				getOtherwise().clear();
				getOtherwise().addAll((Collection<? extends Step>)newValue);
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
			case FlowPackage.CHOICE__WHENS:
				getWhens().clear();
				return;
			case FlowPackage.CHOICE__OTHERWISE:
				getOtherwise().clear();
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
			case FlowPackage.CHOICE__WHENS:
				return whens != null && !whens.isEmpty();
			case FlowPackage.CHOICE__OTHERWISE:
				return otherwise != null && !otherwise.isEmpty();
		}
		return super.eIsSet(featureID);
	}

} //ChoiceImpl
