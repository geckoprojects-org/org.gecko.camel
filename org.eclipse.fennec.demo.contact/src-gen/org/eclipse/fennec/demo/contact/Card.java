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
package org.eclipse.fennec.demo.contact;

import java.util.Date;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

import org.osgi.annotation.versioning.ProviderType;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Card</b></em>'.
 * <!-- end-user-doc -->
 *
 * <!-- begin-model-doc -->
 * A contact card of one person.
 * <!-- end-model-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link org.eclipse.fennec.demo.contact.Card#getId <em>Id</em>}</li>
 *   <li>{@link org.eclipse.fennec.demo.contact.Card#getFormattedName <em>Formatted Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.demo.contact.Card#getGivenName <em>Given Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.demo.contact.Card#getFamilyName <em>Family Name</em>}</li>
 *   <li>{@link org.eclipse.fennec.demo.contact.Card#getBirthday <em>Birthday</em>}</li>
 *   <li>{@link org.eclipse.fennec.demo.contact.Card#getEmails <em>Emails</em>}</li>
 *   <li>{@link org.eclipse.fennec.demo.contact.Card#getPhones <em>Phones</em>}</li>
 * </ul>
 *
 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard()
 * @model
 * @generated
 */
@ProviderType
public interface Card extends EObject {
	/**
	 * Returns the value of the '<em><b>Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Identity of the card; a repository assigns one (UUID) when it stores a card without.
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Id</em>' attribute.
	 * @see #setId(String)
	 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard_Id()
	 * @model id="true"
	 * @generated
	 */
	String getId();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.demo.contact.Card#getId <em>Id</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Id</em>' attribute.
	 * @see #getId()
	 * @generated
	 */
	void setId(String value);

	/**
	 * Returns the value of the '<em><b>Formatted Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Formatted Name</em>' attribute.
	 * @see #setFormattedName(String)
	 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard_FormattedName()
	 * @model
	 * @generated
	 */
	String getFormattedName();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.demo.contact.Card#getFormattedName <em>Formatted Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Formatted Name</em>' attribute.
	 * @see #getFormattedName()
	 * @generated
	 */
	void setFormattedName(String value);

	/**
	 * Returns the value of the '<em><b>Given Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Given Name</em>' attribute.
	 * @see #setGivenName(String)
	 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard_GivenName()
	 * @model
	 * @generated
	 */
	String getGivenName();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.demo.contact.Card#getGivenName <em>Given Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Given Name</em>' attribute.
	 * @see #getGivenName()
	 * @generated
	 */
	void setGivenName(String value);

	/**
	 * Returns the value of the '<em><b>Family Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Family Name</em>' attribute.
	 * @see #setFamilyName(String)
	 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard_FamilyName()
	 * @model
	 * @generated
	 */
	String getFamilyName();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.demo.contact.Card#getFamilyName <em>Family Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Family Name</em>' attribute.
	 * @see #getFamilyName()
	 * @generated
	 */
	void setFamilyName(String value);

	/**
	 * Returns the value of the '<em><b>Birthday</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Birthday</em>' attribute.
	 * @see #setBirthday(Date)
	 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard_Birthday()
	 * @model
	 * @generated
	 */
	Date getBirthday();

	/**
	 * Sets the value of the '{@link org.eclipse.fennec.demo.contact.Card#getBirthday <em>Birthday</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Birthday</em>' attribute.
	 * @see #getBirthday()
	 * @generated
	 */
	void setBirthday(Date value);

	/**
	 * Returns the value of the '<em><b>Emails</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.demo.contact.Email}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Emails</em>' containment reference list.
	 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard_Emails()
	 * @model containment="true"
	 * @generated
	 */
	EList<Email> getEmails();

	/**
	 * Returns the value of the '<em><b>Phones</b></em>' containment reference list.
	 * The list contents are of type {@link org.eclipse.fennec.demo.contact.Phone}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Phones</em>' containment reference list.
	 * @see org.eclipse.fennec.demo.contact.ContactPackage#getCard_Phones()
	 * @model containment="true"
	 * @generated
	 */
	EList<Phone> getPhones();

} // Card
