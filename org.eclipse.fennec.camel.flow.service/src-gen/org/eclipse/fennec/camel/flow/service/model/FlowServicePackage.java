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
package org.eclipse.fennec.camel.flow.service.model;


import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;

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
 * What the DDSR service CamelFlow answers: the outcome of a deployment and the state of a flow in its executor.
 * <!-- end-model-doc -->
 * @see org.eclipse.fennec.camel.flow.service.model.FlowServiceFactory
 * @model kind="package"
 * @generated
 */
@ProviderType
@EPackage(uri = FlowServicePackage.eNS_URI, fingerprint = "fp1:c56f11287da8de9ed2d2a494c1a40ee8a2c6c003c4afac5c7cd9f41e485923c8", genModel = "/model/camel-flow-service.genmodel", genModelSourceLocations = {"model/camel-flow-service.genmodel","org.eclipse.fennec.camel.flow.service/model/camel-flow-service.genmodel"}, ecore = "/model/camel-flow-service.ecore", ecoreSourceLocations = "/model/camel-flow-service.ecore")
public interface FlowServicePackage extends org.eclipse.emf.ecore.EPackage {
	/**
	 * The package name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNAME = "model";

	/**
	 * The package namespace URI.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_URI = "http://fennec.eclipse.org/camel/flow/service/1.0";

	/**
	 * The package namespace name.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	String eNS_PREFIX = "flowservice";

	/**
	 * The singleton instance of the package.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	FlowServicePackage eINSTANCE = org.eclipse.fennec.camel.flow.service.model.impl.FlowServicePackageImpl.init();

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl <em>Deploy Result</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl
	 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowServicePackageImpl#getDeployResult()
	 * @generated
	 */
	int DEPLOY_RESULT = 0;

	/**
	 * The feature id for the '<em><b>Accepted</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DEPLOY_RESULT__ACCEPTED = 0;

	/**
	 * The feature id for the '<em><b>Feature Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DEPLOY_RESULT__FEATURE_ID = 1;

	/**
	 * The feature id for the '<em><b>Feature Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DEPLOY_RESULT__FEATURE_VERSION = 2;

	/**
	 * The feature id for the '<em><b>Flow Ids</b></em>' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DEPLOY_RESULT__FLOW_IDS = 3;

	/**
	 * The feature id for the '<em><b>Problems</b></em>' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DEPLOY_RESULT__PROBLEMS = 4;

	/**
	 * The number of structural features of the '<em>Deploy Result</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DEPLOY_RESULT_FEATURE_COUNT = 5;

	/**
	 * The number of operations of the '<em>Deploy Result</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int DEPLOY_RESULT_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl <em>Flow Report</em>}' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl
	 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowServicePackageImpl#getFlowReport()
	 * @generated
	 */
	int FLOW_REPORT = 1;

	/**
	 * The feature id for the '<em><b>Flow Id</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT__FLOW_ID = 0;

	/**
	 * The feature id for the '<em><b>Flow Version</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT__FLOW_VERSION = 1;

	/**
	 * The feature id for the '<em><b>State</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT__STATE = 2;

	/**
	 * The feature id for the '<em><b>Since</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT__SINCE = 3;

	/**
	 * The feature id for the '<em><b>Missing</b></em>' attribute list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT__MISSING = 4;

	/**
	 * The feature id for the '<em><b>Failure</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT__FAILURE = 5;

	/**
	 * The number of structural features of the '<em>Flow Report</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT_FEATURE_COUNT = 6;

	/**
	 * The number of operations of the '<em>Flow Report</em>' class.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 * @ordered
	 */
	int FLOW_REPORT_OPERATION_COUNT = 0;

	/**
	 * The meta object id for the '{@link org.eclipse.fennec.camel.flow.service.model.FlowRunState <em>Flow Run State</em>}' enum.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowRunState
	 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowServicePackageImpl#getFlowRunState()
	 * @generated
	 */
	int FLOW_RUN_STATE = 2;


	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult <em>Deploy Result</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Deploy Result</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.DeployResult
	 * @generated
	 */
	EClass getDeployResult();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#isAccepted <em>Accepted</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Accepted</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.DeployResult#isAccepted()
	 * @see #getDeployResult()
	 * @generated
	 */
	EAttribute getDeployResult_Accepted();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureId <em>Feature Id</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Feature Id</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureId()
	 * @see #getDeployResult()
	 * @generated
	 */
	EAttribute getDeployResult_FeatureId();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureVersion <em>Feature Version</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Feature Version</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.DeployResult#getFeatureVersion()
	 * @see #getDeployResult()
	 * @generated
	 */
	EAttribute getDeployResult_FeatureVersion();

	/**
	 * Returns the meta object for the attribute list '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getFlowIds <em>Flow Ids</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute list '<em>Flow Ids</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.DeployResult#getFlowIds()
	 * @see #getDeployResult()
	 * @generated
	 */
	EAttribute getDeployResult_FlowIds();

	/**
	 * Returns the meta object for the attribute list '{@link org.eclipse.fennec.camel.flow.service.model.DeployResult#getProblems <em>Problems</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute list '<em>Problems</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.DeployResult#getProblems()
	 * @see #getDeployResult()
	 * @generated
	 */
	EAttribute getDeployResult_Problems();

	/**
	 * Returns the meta object for class '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport <em>Flow Report</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for class '<em>Flow Report</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowReport
	 * @generated
	 */
	EClass getFlowReport();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowId <em>Flow Id</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Flow Id</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowId()
	 * @see #getFlowReport()
	 * @generated
	 */
	EAttribute getFlowReport_FlowId();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowVersion <em>Flow Version</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Flow Version</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowReport#getFlowVersion()
	 * @see #getFlowReport()
	 * @generated
	 */
	EAttribute getFlowReport_FlowVersion();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getState <em>State</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>State</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowReport#getState()
	 * @see #getFlowReport()
	 * @generated
	 */
	EAttribute getFlowReport_State();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getSince <em>Since</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Since</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowReport#getSince()
	 * @see #getFlowReport()
	 * @generated
	 */
	EAttribute getFlowReport_Since();

	/**
	 * Returns the meta object for the attribute list '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getMissing <em>Missing</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute list '<em>Missing</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowReport#getMissing()
	 * @see #getFlowReport()
	 * @generated
	 */
	EAttribute getFlowReport_Missing();

	/**
	 * Returns the meta object for the attribute '{@link org.eclipse.fennec.camel.flow.service.model.FlowReport#getFailure <em>Failure</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for the attribute '<em>Failure</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowReport#getFailure()
	 * @see #getFlowReport()
	 * @generated
	 */
	EAttribute getFlowReport_Failure();

	/**
	 * Returns the meta object for enum '{@link org.eclipse.fennec.camel.flow.service.model.FlowRunState <em>Flow Run State</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the meta object for enum '<em>Flow Run State</em>'.
	 * @see org.eclipse.fennec.camel.flow.service.model.FlowRunState
	 * @generated
	 */
	EEnum getFlowRunState();

	/**
	 * Returns the factory that creates the instances of the model.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the factory that creates the instances of the model.
	 * @generated
	 */
	FlowServiceFactory getFlowServiceFactory();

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
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl <em>Deploy Result</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.flow.service.model.impl.DeployResultImpl
		 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowServicePackageImpl#getDeployResult()
		 * @generated
		 */
		EClass DEPLOY_RESULT = eINSTANCE.getDeployResult();

		/**
		 * The meta object literal for the '<em><b>Accepted</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DEPLOY_RESULT__ACCEPTED = eINSTANCE.getDeployResult_Accepted();

		/**
		 * The meta object literal for the '<em><b>Feature Id</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DEPLOY_RESULT__FEATURE_ID = eINSTANCE.getDeployResult_FeatureId();

		/**
		 * The meta object literal for the '<em><b>Feature Version</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DEPLOY_RESULT__FEATURE_VERSION = eINSTANCE.getDeployResult_FeatureVersion();

		/**
		 * The meta object literal for the '<em><b>Flow Ids</b></em>' attribute list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DEPLOY_RESULT__FLOW_IDS = eINSTANCE.getDeployResult_FlowIds();

		/**
		 * The meta object literal for the '<em><b>Problems</b></em>' attribute list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute DEPLOY_RESULT__PROBLEMS = eINSTANCE.getDeployResult_Problems();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl <em>Flow Report</em>}' class.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowReportImpl
		 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowServicePackageImpl#getFlowReport()
		 * @generated
		 */
		EClass FLOW_REPORT = eINSTANCE.getFlowReport();

		/**
		 * The meta object literal for the '<em><b>Flow Id</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute FLOW_REPORT__FLOW_ID = eINSTANCE.getFlowReport_FlowId();

		/**
		 * The meta object literal for the '<em><b>Flow Version</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute FLOW_REPORT__FLOW_VERSION = eINSTANCE.getFlowReport_FlowVersion();

		/**
		 * The meta object literal for the '<em><b>State</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute FLOW_REPORT__STATE = eINSTANCE.getFlowReport_State();

		/**
		 * The meta object literal for the '<em><b>Since</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute FLOW_REPORT__SINCE = eINSTANCE.getFlowReport_Since();

		/**
		 * The meta object literal for the '<em><b>Missing</b></em>' attribute list feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute FLOW_REPORT__MISSING = eINSTANCE.getFlowReport_Missing();

		/**
		 * The meta object literal for the '<em><b>Failure</b></em>' attribute feature.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @generated
		 */
		EAttribute FLOW_REPORT__FAILURE = eINSTANCE.getFlowReport_Failure();

		/**
		 * The meta object literal for the '{@link org.eclipse.fennec.camel.flow.service.model.FlowRunState <em>Flow Run State</em>}' enum.
		 * <!-- begin-user-doc -->
		 * <!-- end-user-doc -->
		 * @see org.eclipse.fennec.camel.flow.service.model.FlowRunState
		 * @see org.eclipse.fennec.camel.flow.service.model.impl.FlowServicePackageImpl#getFlowRunState()
		 * @generated
		 */
		EEnum FLOW_RUN_STATE = eINSTANCE.getFlowRunState();

	}

} //FlowServicePackage
