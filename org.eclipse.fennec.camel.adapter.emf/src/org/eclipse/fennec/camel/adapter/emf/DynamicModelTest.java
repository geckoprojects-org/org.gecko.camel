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
package org.eclipse.fennec.camel.adapter.emf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.camel.CamelContext;
import org.apache.camel.karaf.core.OsgiDefaultCamelContext;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.support.DefaultExchange;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.impl.DynamicEObjectImpl;
import org.eclipse.fennec.camel.flow.DataFormatRef;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowFactory;
import org.eclipse.fennec.camel.flow.Log;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.SetBody;
import org.eclipse.fennec.camel.flow.Unmarshal;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;
import org.eclipse.fennec.camel.flow.runtime.FlowState;
import org.eclipse.fennec.camel.flow.runtime.FlowStatus;
import org.eclipse.fennec.emf.osgi.ResourceSetFactory;
import org.eclipse.fennec.emf.osgi.configurator.EPackageConfigurator;
import org.eclipse.fennec.emf.osgi.constants.EMFNamespaces;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Models provided by the runtime (#16): in the portal a model is no bundle of the catalog but an
 * EPackage loaded at runtime (Model Atlas) and registered with Fennec EMF OSGi the way its
 * {@code DynamicPackageLoader} does it, as {@link EPackageConfigurator} and {@link EPackage} services
 * with {@code emf.name}, {@code emf.nsURI} and {@code emf.registration=dynamic}. A flow that names the
 * model waits until the {@link ResourceSetFactory} carries its nsURI, and the emf data format yields
 * {@link DynamicEObjectImpl DynamicEObjects}.
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
class DynamicModelTest {

	private static final String PID = "org.eclipse.fennec.camel.flow.executor";
	private static final String NS_URI = "http://example.org/dynamic/shop/1.0";
	private static final String FLOW_ID = "dynamic-shop";

	private final List<ServiceRegistration<?>> registrations = new ArrayList<>();
	private Configuration configuration;
	private CamelContext camel;

	@AfterEach
	void cleanUp() throws Exception {
		if (configuration != null) {
			configuration.delete();
		}
		if (camel != null) {
			camel.close();
		}
		registrations.forEach(ServiceRegistration::unregister);
		EPackage.Registry.INSTANCE.remove(NS_URI);
	}

	@Test
	void flowWaitsForTheDynamicModelAndReadsDynamicEObjects(@InjectBundleContext BundleContext context,
			@InjectService ConfigurationAdmin configurationAdmin) throws Exception {
		configuration = configurationAdmin.getFactoryConfiguration(PID, FLOW_ID, "?");
		Dictionary<String, Object> properties = new Hashtable<>();
		properties.put("flow", flow());
		configuration.update(properties);

		FlowStatus waiting = await(context, FlowStatus.class, "(flow.id=" + FLOW_ID + ")(flow.state=WAITING)");
		assertNotNull(waiting, "flow not waiting for its model");
		assertEquals(FlowState.WAITING, waiting.getState());
		assertNull(context.getServiceReferences(FlowStatus.class,
				"(&(flow.id=" + FLOW_ID + ")(flow.state=RUNNING))").stream().findFirst().orElse(null),
				"flow running without its model");

		register(context, shop());

		assertNotNull(await(context, FlowStatus.class, "(flow.id=" + FLOW_ID + ")(flow.state=RUNNING)"),
				() -> "flow not running after the dynamic model came; " + services(context));
		ResourceSetFactory factory = await(context, ResourceSetFactory.class, "(emf.nsURI=" + NS_URI + ")");
		assertNotNull(factory, "resource set factory without the nsURI of the dynamic model");

		camel = new OsgiDefaultCamelContext(context);
		camel.start();
		DataFormat emf = camel.createDataFormat("emf");
		emf.getClass().getMethod("setFormat", String.class).invoke(emf, "xmi");
		emf.getClass().getMethod("setNsURI", String.class).invoke(emf, NS_URI);
		Object order = emf.unmarshal(new DefaultExchange(camel),
				new ByteArrayInputStream(order("4711").getBytes(StandardCharsets.UTF_8)));
		EObject dynamic = assertInstanceOf(DynamicEObjectImpl.class, order);
		assertEquals("Order", dynamic.eClass().getName());
		assertEquals("4711", dynamic.eGet(dynamic.eClass().getEStructuralFeature("number")));
	}

	/** The model as the Model Atlas would deliver it: an EPackage without generated code. */
	private static EPackage shop() {
		EcoreFactory f = EcoreFactory.eINSTANCE;
		EPackage shop = f.createEPackage();
		shop.setName("shop");
		shop.setNsPrefix("shop");
		shop.setNsURI(NS_URI);
		EClass order = f.createEClass();
		order.setName("Order");
		EAttribute number = f.createEAttribute();
		number.setName("number");
		number.setEType(EcorePackage.Literals.ESTRING);
		order.getEStructuralFeatures().add(number);
		shop.getEClassifiers().add(order);
		return shop;
	}

	/** Registers the model like emf.osgi's DynamicPackageLoader. */
	private void register(BundleContext context, EPackage ePackage) {
		Dictionary<String, Object> properties = new Hashtable<>();
		properties.put(EMFNamespaces.EMF_NAME, ePackage.getName());
		properties.put(EMFNamespaces.EMF_MODEL_NSURI, ePackage.getNsURI());
		properties.put(EMFNamespaces.EMF_MODEL_REGISTRATION, EMFNamespaces.MODEL_REGISTRATION_DYNAMIC);
		EPackage.Registry.INSTANCE.put(ePackage.getNsURI(), ePackage);
		registrations.add(context.registerService(EPackageConfigurator.class, new EPackageConfigurator() {

			@Override
			public void configureEPackage(EPackage.Registry registry) {
				registry.put(ePackage.getNsURI(), ePackage);
			}

			@Override
			public void unconfigureEPackage(EPackage.Registry registry) {
				registry.remove(ePackage.getNsURI());
			}
		}, properties));
		registrations.add(context.registerService(EPackage.class, ePackage, properties));
	}

	private static String order(String number) {
		return "<shop:Order xmi:version=\"2.0\" xmlns:xmi=\"http://www.omg.org/XMI\" xmlns:shop=\"" + NS_URI
				+ "\" number=\"" + number + "\"/>";
	}

	/** timer -> an order as XMI -> emf (nsURI of the dynamic model) -> log. */
	private static String flow() throws Exception {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId(FLOW_ID);
		flow.setVersion("1.0.0");
		Route route = f.createRoute();
		route.setId("orders");
		Endpoint timer = f.createEndpoint();
		timer.setScheme("timer");
		timer.setPath(FLOW_ID);
		timer.getParameters().add(property("period", "200"));
		route.setFrom(timer);
		SetBody body = f.createSetBody();
		Expression expression = f.createExpression();
		expression.setLanguage("constant");
		expression.setText(order("1"));
		body.setExpression(expression);
		route.getSteps().add(body);
		Unmarshal unmarshal = f.createUnmarshal();
		DataFormatRef emf = f.createDataFormatRef();
		emf.setName("emf");
		emf.getProperties().add(property("format", "xmi"));
		emf.getProperties().add(property(FunctionalRequirement.MODEL_PROPERTY, NS_URI));
		unmarshal.setDataFormat(emf);
		route.getSteps().add(unmarshal);
		Log log = f.createLog();
		log.setMessage("order ${body}");
		route.getSteps().add(log);
		flow.getRoutes().add(route);
		return FlowXmi.toXmi(flow);
	}

	private static Property property(String name, String value) {
		Property p = FlowFactory.eINSTANCE.createProperty();
		p.setName(name);
		p.setValue(value);
		return p;
	}

	/** What emf.osgi registered, for the failure message. */
	private static String services(BundleContext context) {
		StringBuilder b = new StringBuilder();
		for (String type : List.of(ResourceSetFactory.class.getName(), EPackage.Registry.class.getName(),
				FlowStatus.class.getName())) {
			try {
				ServiceReference<?>[] references = context.getServiceReferences(type, null);
				for (ServiceReference<?> r : references == null ? new ServiceReference<?>[0] : references) {
					b.append('\n').append(type);
					for (String key : r.getPropertyKeys()) {
						Object value = r.getProperty(key);
						b.append(' ').append(key).append('=')
								.append(value instanceof Object[] a ? Arrays.toString(a) : String.valueOf(value));
					}
				}
			} catch (InvalidSyntaxException e) {
				throw new IllegalStateException(e);
			}
		}
		return b.toString();
	}

	private static <T> T await(BundleContext context, Class<T> type, String filter) throws Exception {
		ServiceTracker<T, T> tracker = new ServiceTracker<>(context,
				FrameworkUtil.createFilter("(&(objectClass=" + type.getName() + ")" + filter + ")"), null);
		tracker.open();
		try {
			return tracker.waitForService(TimeUnit.SECONDS.toMillis(30));
		} finally {
			tracker.close();
		}
	}
}
