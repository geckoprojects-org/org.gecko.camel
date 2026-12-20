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
 *     Mark Hoffmann - initial API and implementation
 */
package org.eclipse.fennec.camel.flow.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.InternalEObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowFactory;
import org.eclipse.fennec.camel.flow.ModelRef;
import org.eclipse.fennec.camel.flow.Route;
import org.junit.jupiter.api.Test;

/**
 * The namespace rule: the models a flow document uses are requirements in the namespace
 * {@value FunctionalRequirement#MODEL}.
 */
class DocumentModelsTest {

	private static final String FLOW_EXTENSION = "http://example.org/flow/extension/1.0";
	private static final String SERVICES = "http://example.org/services/1.0";
	private static final String ADDRESSBOOK = "http://fennec.eclipse.org/demo/addressbook/1.0";

	@Test
	void aDocumentRequiresItsPackagesAndWhatItRefersTo() {
		EPackage extension = ePackage("ext", FLOW_EXTENSION);
		EClass process = eClass(extension, "Process");
		EClass task = eClass(extension, "Task");
		EReference tasks = reference(process, "tasks", task, true);
		EReference classifier = reference(task, "classifier", EcorePackage.Literals.EOBJECT, false);
		EClass contract = eClass(ePackage("services", SERVICES), "ServiceInterface");

		EObject document = EcoreUtil.create(process);
		@SuppressWarnings("unchecked")
		List<EObject> content = (List<EObject>) document.eGet(tasks);
		// a class of a model, not loaded: the model is named by the href
		content.add(task(task, classifier, proxy(EcoreFactory.eINSTANCE.createEClass(), ADDRESSBOOK + "#//Person")));
		// a contract of a catalog: its class names the model, the href does not
		content.add(task(task, classifier, proxy(EcoreUtil.create(contract), "ddsr://contracts#flow.test.VirtualPlug")));
		// a class of Ecore: in the base of the platform
		content.add(task(task, classifier, EcorePackage.Literals.EOBJECT));

		List<FunctionalRequirement> models = FunctionalRequirement.models(document);
		assertEquals(List.of(FLOW_EXTENSION, ADDRESSBOOK, SERVICES),
				models.stream().map(FunctionalRequirement::name).toList());
		assertTrue(models.stream().allMatch(m -> FunctionalRequirement.MODEL.equals(m.namespace())), models.toString());
		assertEquals("flow, Task classifier", models.get(1).usage());
		assertEquals("(uri=" + ADDRESSBOOK + ")", models.get(1).filter());
	}

	@Test
	void theFlowModelItselfIsNoRequirement() {
		Flow flow = FlowFactory.eINSTANCE.createFlow();
		flow.setId("timer-log");
		Route route = FlowFactory.eINSTANCE.createRoute();
		route.setId("r1");
		Endpoint timer = FlowFactory.eINSTANCE.createEndpoint();
		timer.setScheme("timer");
		route.setFrom(timer);
		flow.getRoutes().add(route);
		assertEquals(List.of(), FunctionalRequirement.models(flow));
		assertEquals(List.of(FunctionalRequirement.component("timer", "route r1, from")), FunctionalRequirement.of(flow));

		ModelRef model = FlowFactory.eINSTANCE.createModelRef();
		model.setNsURI(ADDRESSBOOK);
		flow.getModels().add(model);
		assertEquals(FunctionalRequirement.model(ADDRESSBOOK, "flow, models"), FunctionalRequirement.of(flow).get(1));
	}

	private static EPackage ePackage(String name, String nsURI) {
		EPackage p = EcoreFactory.eINSTANCE.createEPackage();
		p.setName(name);
		p.setNsPrefix(name);
		p.setNsURI(nsURI);
		return p;
	}

	private static EClass eClass(EPackage p, String name) {
		EClass c = EcoreFactory.eINSTANCE.createEClass();
		c.setName(name);
		p.getEClassifiers().add(c);
		return c;
	}

	private static EReference reference(EClass owner, String name, EClass type, boolean containment) {
		EReference r = EcoreFactory.eINSTANCE.createEReference();
		r.setName(name);
		r.setEType(type);
		r.setContainment(containment);
		r.setUpperBound(containment ? -1 : 1);
		owner.getEStructuralFeatures().add(r);
		return r;
	}

	private static EObject task(EClass task, EReference classifier, EObject target) {
		EObject t = EcoreUtil.create(task);
		t.eSet(classifier, target);
		return t;
	}

	private static EObject proxy(EObject object, String uri) {
		((InternalEObject) object).eSetProxyURI(URI.createURI(uri));
		return object;
	}
}
