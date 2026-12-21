/**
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
package org.eclipse.fennec.camel.flow.service.model.impl;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;

import org.eclipse.emf.ecore.impl.EPackageImpl;

import org.eclipse.fennec.camel.flow.service.model.DeployResult;
import org.eclipse.fennec.camel.flow.service.model.FlowReport;
import org.eclipse.fennec.camel.flow.service.model.FlowRunState;
import org.eclipse.fennec.camel.flow.service.model.FlowServiceFactory;
import org.eclipse.fennec.camel.flow.service.model.FlowServicePackage;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model <b>Package</b>.
 * <!-- end-user-doc -->
 * @generated
 */
public class FlowServicePackageImpl extends EPackageImpl implements FlowServicePackage {
	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass deployResultEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EClass flowReportEClass = null;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private EEnum flowRunStateEEnum = null;

	/**
	 * Creates an instance of the model <b>Package</b>, registered with
	 * {@link org.eclipse.emf.ecore.EPackage.Registry EPackage.Registry} by the package
	 * package URI value.
	 * <p>Note: the correct way to create the package is via the static
	 * factory method {@link #init init()}, which also performs
	 * initialization of the package, or returns the registered package,
	 * if one already exists.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.emf.ecore.EPackage.Registry
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowServicePackage#eNS_URI
	 * @see #init()
	 * @generated
	 */
	private FlowServicePackageImpl() {
		super(eNS_URI, FlowServiceFactory.eINSTANCE);
	}
	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private static boolean isInited = false;

	/**
	 * Creates, registers, and initializes the <b>Package</b> for this model, and for any others upon which it depends.
	 *
	 * <p>This method is used to initialize {@link FlowServicePackage#eINSTANCE} when that field is accessed.
	 * Clients should not invoke it directly. Instead, they should simply access that field to obtain the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #eNS_URI
	 * @see #createPackageContents()
	 * @see #initializePackageContents()
	 * @generated
	 */
	public static FlowServicePackage init() {
		if (isInited) return (FlowServicePackage)EPackage.Registry.INSTANCE.getEPackage(FlowServicePackage.eNS_URI);

		// Obtain or create and register package
		Object registeredFlowServicePackage = EPackage.Registry.INSTANCE.get(eNS_URI);
		FlowServicePackageImpl theFlowServicePackage = registeredFlowServicePackage instanceof FlowServicePackageImpl ? (FlowServicePackageImpl)registeredFlowServicePackage : new FlowServicePackageImpl();

		isInited = true;

		// Create package meta-data objects
		theFlowServicePackage.createPackageContents();

		// Initialize created meta-data
		theFlowServicePackage.initializePackageContents();

		// Mark meta-data to indicate it can't be changed
		theFlowServicePackage.freeze();

		// Update the registry and return the package
		EPackage.Registry.INSTANCE.put(FlowServicePackage.eNS_URI, theFlowServicePackage);
		return theFlowServicePackage;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getDeployResult() {
		return deployResultEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getDeployResult_Accepted() {
		return (EAttribute)deployResultEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getDeployResult_FeatureId() {
		return (EAttribute)deployResultEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getDeployResult_FeatureVersion() {
		return (EAttribute)deployResultEClass.getEStructuralFeatures().get(2);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getDeployResult_FlowIds() {
		return (EAttribute)deployResultEClass.getEStructuralFeatures().get(3);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getDeployResult_Problems() {
		return (EAttribute)deployResultEClass.getEStructuralFeatures().get(4);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EClass getFlowReport() {
		return flowReportEClass;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getFlowReport_FlowId() {
		return (EAttribute)flowReportEClass.getEStructuralFeatures().get(0);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getFlowReport_FlowVersion() {
		return (EAttribute)flowReportEClass.getEStructuralFeatures().get(1);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getFlowReport_State() {
		return (EAttribute)flowReportEClass.getEStructuralFeatures().get(2);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getFlowReport_Since() {
		return (EAttribute)flowReportEClass.getEStructuralFeatures().get(3);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getFlowReport_Missing() {
		return (EAttribute)flowReportEClass.getEStructuralFeatures().get(4);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EAttribute getFlowReport_Failure() {
		return (EAttribute)flowReportEClass.getEStructuralFeatures().get(5);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EEnum getFlowRunState() {
		return flowRunStateEEnum;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public FlowServiceFactory getFlowServiceFactory() {
		return (FlowServiceFactory)getEFactoryInstance();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private boolean isCreated = false;

	/**
	 * Creates the meta-model objects for the package.  This method is
	 * guarded to have no affect on any invocation but its first.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public void createPackageContents() {
		if (isCreated) return;
		isCreated = true;

		// Create classes and their features
		deployResultEClass = createEClass(DEPLOY_RESULT);
		createEAttribute(deployResultEClass, DEPLOY_RESULT__ACCEPTED);
		createEAttribute(deployResultEClass, DEPLOY_RESULT__FEATURE_ID);
		createEAttribute(deployResultEClass, DEPLOY_RESULT__FEATURE_VERSION);
		createEAttribute(deployResultEClass, DEPLOY_RESULT__FLOW_IDS);
		createEAttribute(deployResultEClass, DEPLOY_RESULT__PROBLEMS);

		flowReportEClass = createEClass(FLOW_REPORT);
		createEAttribute(flowReportEClass, FLOW_REPORT__FLOW_ID);
		createEAttribute(flowReportEClass, FLOW_REPORT__FLOW_VERSION);
		createEAttribute(flowReportEClass, FLOW_REPORT__STATE);
		createEAttribute(flowReportEClass, FLOW_REPORT__SINCE);
		createEAttribute(flowReportEClass, FLOW_REPORT__MISSING);
		createEAttribute(flowReportEClass, FLOW_REPORT__FAILURE);

		// Create enums
		flowRunStateEEnum = createEEnum(FLOW_RUN_STATE);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	private boolean isInitialized = false;

	/**
	 * Complete the initialization of the package and its meta-model.  This
	 * method is guarded to have no affect on any invocation but its first.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public void initializePackageContents() {
		if (isInitialized) return;
		isInitialized = true;

		// Initialize package
		setName(eNAME);
		setNsPrefix(eNS_PREFIX);
		setNsURI(eNS_URI);

		// Create type parameters

		// Set bounds for type parameters

		// Add supertypes to classes

		// Initialize classes, features, and operations; add parameters
		initEClass(deployResultEClass, DeployResult.class, "DeployResult", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getDeployResult_Accepted(), ecorePackage.getEBoolean(), "accepted", null, 1, 1, DeployResult.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getDeployResult_FeatureId(), ecorePackage.getEString(), "featureId", null, 0, 1, DeployResult.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getDeployResult_FeatureVersion(), ecorePackage.getEString(), "featureVersion", null, 0, 1, DeployResult.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getDeployResult_FlowIds(), ecorePackage.getEString(), "flowIds", null, 0, -1, DeployResult.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getDeployResult_Problems(), ecorePackage.getEString(), "problems", null, 0, -1, DeployResult.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);

		initEClass(flowReportEClass, FlowReport.class, "FlowReport", !IS_ABSTRACT, !IS_INTERFACE, IS_GENERATED_INSTANCE_CLASS);
		initEAttribute(getFlowReport_FlowId(), ecorePackage.getEString(), "flowId", null, 1, 1, FlowReport.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getFlowReport_FlowVersion(), ecorePackage.getEString(), "flowVersion", null, 0, 1, FlowReport.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getFlowReport_State(), this.getFlowRunState(), "state", null, 1, 1, FlowReport.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getFlowReport_Since(), ecorePackage.getEString(), "since", null, 0, 1, FlowReport.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getFlowReport_Missing(), ecorePackage.getEString(), "missing", null, 0, -1, FlowReport.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);
		initEAttribute(getFlowReport_Failure(), ecorePackage.getEString(), "failure", null, 0, 1, FlowReport.class, !IS_TRANSIENT, !IS_VOLATILE, IS_CHANGEABLE, !IS_UNSETTABLE, !IS_ID, IS_UNIQUE, !IS_DERIVED, IS_ORDERED);

		// Initialize enums and add enum literals
		initEEnum(flowRunStateEEnum, FlowRunState.class, "FlowRunState");
		addEEnumLiteral(flowRunStateEEnum, FlowRunState.UNKNOWN);
		addEEnumLiteral(flowRunStateEEnum, FlowRunState.DEPLOYED);
		addEEnumLiteral(flowRunStateEEnum, FlowRunState.WAITING);
		addEEnumLiteral(flowRunStateEEnum, FlowRunState.RUNNING);
		addEEnumLiteral(flowRunStateEEnum, FlowRunState.FAILED);
		addEEnumLiteral(flowRunStateEEnum, FlowRunState.STOPPED);

		// Create resource
		createResource(eNS_URI);
	}

} //FlowServicePackageImpl
