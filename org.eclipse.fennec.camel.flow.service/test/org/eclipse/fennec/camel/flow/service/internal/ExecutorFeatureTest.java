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
package org.eclipse.fennec.camel.flow.service.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.catalog.resolver.FeatureWriter;
import org.eclipse.fennec.camel.catalog.resolver.FelixCatalogResolver;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowFactory;
import org.eclipse.fennec.camel.flow.Log;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.SetBody;
import org.eclipse.fennec.camel.flow.To;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.service.model.DeployResult;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Deploy and withdraw against the release catalog the scanner builds.
 */
class ExecutorFeatureTest {

	private static Path catalogFile;
	private static Catalog catalog;
	private static TargetPlatform platform;
	private static String digest;

	@TempDir
	Path dir;

	private ExecutorFeature executor;

	@BeforeAll
	static void loadCatalog() throws Exception {
		catalogFile = Path.of(System.getProperty("catalog.dir")).resolve("camel-4.18.4.catalog");
		catalog = CamelFlowService.load(catalogFile);
		platform = catalog.getPlatforms().stream().filter(p -> p.getName().equals("linux-x86_64")).findFirst()
				.orElseThrow();
		digest = CamelFlowService.sha256(catalogFile);
	}

	@BeforeEach
	void setUp() throws Exception {
		executor = executor();
	}

	private ExecutorFeature executor() throws Exception {
		return new ExecutorFeature(new ExecutorFeature.Setup(catalog, digest, platform, new FelixCatalogResolver(),
				"demo", dir.resolve("executor.json"), dir.resolve("variables.json"), dir.resolve("flows")));
	}

	@Test
	void deploy_writesTheFeatureWithTheFlow() throws Exception {
		DeployResult result = executor.deploy(FlowXmi.toXmi(ticker("1.0.0")));
		assertTrue(result.isAccepted(), result.getProblems().toString());
		assertTrue(result.getProblems().isEmpty(), result.getProblems().toString());
		assertEquals("org.geckoprojects.camel.executor:demo:1.0.1", result.getFeatureId());
		assertEquals("1.0.1", result.getFeatureVersion());
		assertEquals(List.of("ticker"), result.getFlowIds());
		String json = Files.readString(dir.resolve("executor.json"), StandardCharsets.UTF_8);
		assertTrue(json.contains("\"id\": \"org.geckoprojects.camel.executor:demo:1.0.1\""), json);
		assertTrue(json.contains("\"" + FeatureWriter.EXECUTOR_PID + "~ticker\": {"), json);
		assertTrue(json.contains("$simple{header.CamelTimerCounter}"), "the feature syntax of simple");
		assertTrue(json.contains("camel-timer"), "the timer component is in the feature");
		assertTrue(Files.exists(dir.resolve("flows/ticker.flow")));
		assertEquals(Map.of("ticker", "1.0.0"), executor.deployed());
	}

	@Test
	void deploy_replacesTheFlowWithTheSameId() throws Exception {
		assertTrue(executor.deploy(FlowXmi.toXmi(ticker("1.0.0"))).isAccepted());
		DeployResult result = executor.deploy(FlowXmi.toXmi(ticker("1.0.1")));
		assertTrue(result.isAccepted(), result.getProblems().toString());
		assertEquals("1.0.2", result.getFeatureVersion());
		assertEquals(List.of("ticker"), result.getFlowIds());
		assertEquals(Map.of("ticker", "1.0.1"), executor.deployed());
	}

	@Test
	void deploy_twoFlowsInOneFeature() throws Exception {
		assertTrue(executor.deploy(FlowXmi.toXmi(ticker("1.0.0"))).isAccepted());
		Flow other = ticker("1.0.0");
		other.setId("ticker-2");
		DeployResult result = executor.deploy(FlowXmi.toXmi(other));
		assertTrue(result.isAccepted(), result.getProblems().toString());
		assertEquals(List.of("ticker", "ticker-2"), result.getFlowIds());
		String json = Files.readString(dir.resolve("executor.json"), StandardCharsets.UTF_8);
		assertTrue(json.contains("~ticker\": {") && json.contains("~ticker-2\": {"), json);
	}

	@Test
	void deploy_aFlowTheCatalogCannotResolveChangesNothing() throws Exception {
		assertTrue(executor.deploy(FlowXmi.toXmi(ticker("1.0.0"))).isAccepted());
		String before = Files.readString(dir.resolve("executor.json"));
		Flow unknown = ticker("1.0.0");
		unknown.setId("unknown");
		To to = FlowFactory.eINSTANCE.createTo();
		to.setEndpoint(endpoint("nosuchcomponent", "x"));
		unknown.getRoutes().get(0).getSteps().add(to);
		DeployResult result = executor.deploy(FlowXmi.toXmi(unknown));
		assertFalse(result.isAccepted());
		assertEquals(1, result.getProblems().size(), result.getProblems().toString());
		assertTrue(result.getProblems().get(0).contains("nosuchcomponent"), result.getProblems().get(0));
		assertEquals("1.0.1", result.getFeatureVersion(), "the feature stays");
		assertEquals(List.of("ticker"), result.getFlowIds());
		assertEquals(before, Files.readString(dir.resolve("executor.json")));
		assertFalse(Files.exists(dir.resolve("flows/unknown.flow")));
	}

	@Test
	void deploy_theFlowAsObject() {
		DeployResult result = executor.deploy(ticker("1.0.0"));
		assertTrue(result.isAccepted(), result.getProblems().toString());
		assertEquals(Map.of("ticker", "1.0.0"), executor.deployed());
		assertFalse(executor.deploy((Flow) null).isAccepted());
	}

	@Test
	void deploy_noFlow() {
		DeployResult result = executor.deploy("<no flow/>");
		assertFalse(result.isAccepted());
		assertTrue(result.getProblems().get(0).startsWith("The flow cannot be read"), result.getProblems().get(0));
		assertFalse(Files.exists(dir.resolve("executor.json")));
		assertFalse(executor.deploy("").isAccepted());
	}

	@Test
	void deploy_aFlowWithoutVersionOrWithABadId() throws Exception {
		Flow flow = ticker(null);
		assertTrue(executor.deploy(FlowXmi.toXmi(flow)).getProblems().get(0).contains("needs a version"));
		flow = ticker("1.0.0");
		flow.setId("../etc");
		assertFalse(executor.deploy(FlowXmi.toXmi(flow)).isAccepted());
	}

	@Test
	void deploy_aVariableWithoutValueIsNamed() throws Exception {
		DeployResult result = executor.deploy(FlowXmi.toXmi(contractLookup()));
		assertTrue(result.isAccepted(), result.getProblems().toString());
		assertEquals(1, result.getProblems().size(), result.getProblems().toString());
		assertTrue(result.getProblems().get(0).contains("ddsr.url"), result.getProblems().get(0));

		Files.writeString(dir.resolve("variables.json"), "{\"ddsr.url\": \"http://localhost:8887/ddsr/rest\"}");
		result = executor.deploy(FlowXmi.toXmi(contractLookup()));
		assertTrue(result.isAccepted());
		assertTrue(result.getProblems().isEmpty(), result.getProblems().toString());
	}

	@Test
	void withdraw_theLastFlowRemovesTheFeature() throws Exception {
		assertTrue(executor.deploy(FlowXmi.toXmi(ticker("1.0.0"))).isAccepted());
		Flow other = ticker("1.0.0");
		other.setId("ticker-2");
		assertTrue(executor.deploy(FlowXmi.toXmi(other)).isAccepted());

		DeployResult result = executor.withdraw("ticker");
		assertTrue(result.isAccepted(), result.getProblems().toString());
		assertEquals(List.of("ticker-2"), result.getFlowIds());
		assertEquals("1.0.3", result.getFeatureVersion());
		assertFalse(Files.readString(dir.resolve("executor.json")).contains("~ticker\": {"));
		assertFalse(Files.exists(dir.resolve("flows/ticker.flow")));

		result = executor.withdraw("ticker-2");
		assertTrue(result.isAccepted());
		assertTrue(result.getFlowIds().isEmpty());
		assertEquals(null, result.getFeatureId());
		assertFalse(Files.exists(dir.resolve("executor.json")));
	}

	@Test
	void withdraw_aFlowNotDeployed() {
		DeployResult result = executor.withdraw("nothing");
		assertFalse(result.isAccepted());
		assertTrue(result.isSetAccepted(), "written in XMI although it is the default");
		assertEquals(List.of("The flow nothing is not deployed"), result.getProblems());
	}

	@Test
	void restart_keepsTheFlowsAndTheGeneration() throws Exception {
		assertTrue(executor.deploy(FlowXmi.toXmi(ticker("1.0.0"))).isAccepted());
		ExecutorFeature restarted = executor();
		assertEquals(Map.of("ticker", "1.0.0"), restarted.deployed());
		assertEquals("org.geckoprojects.camel.executor:demo:1.0.1", restarted.featureId());
		DeployResult withdrawn = restarted.withdraw("ticker");
		assertTrue(withdrawn.isAccepted());
		assertEquals(null, withdrawn.getFeatureVersion(), "no feature without flows");
		assertEquals("1.0.3", executor().deploy(FlowXmi.toXmi(ticker("1.0.0"))).getFeatureVersion(),
				"the generation goes on across restarts");
	}

	@Test
	void catalogVersion() {
		assertEquals(catalog.getName() + ":" + catalog.getVersion(), executor.catalogVersion());
	}

	/** timer -> setBody -> log: the first flow of the ddsr-flow editor. */
	static Flow ticker(String version) {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("ticker");
		flow.setVersion(version);
		Route route = f.createRoute();
		route.setId("tick");
		Endpoint timer = endpoint("timer", "tick");
		timer.getParameters().add(parameter("period", "1000"));
		route.setFrom(timer);
		SetBody body = f.createSetBody();
		body.setExpression(expression("constant", "hello"));
		route.getSteps().add(body);
		Log log = f.createLog();
		log.setMessage("tick ${header.CamelTimerCounter}: ${body}");
		route.getSteps().add(log);
		flow.getRoutes().add(route);
		return flow;
	}

	/** timer -> ddsr: needs the variable ddsr.url of the ddsr template. */
	static Flow contractLookup() {
		Flow flow = ticker("1.0.0");
		flow.setId("contract-lookup");
		To to = FlowFactory.eINSTANCE.createTo();
		to.setEndpoint(endpoint("ddsr", "BrokerCatalog/getCatalogEntry"));
		to.getEndpoint().getParameters().add(parameter("arg.name", "${body}"));
		flow.getRoutes().get(0).getSteps().add(1, to);
		return flow;
	}

	private static Endpoint endpoint(String scheme, String path) {
		Endpoint e = FlowFactory.eINSTANCE.createEndpoint();
		e.setScheme(scheme);
		e.setPath(path);
		return e;
	}

	private static Expression expression(String language, String text) {
		Expression e = FlowFactory.eINSTANCE.createExpression();
		e.setLanguage(language);
		e.setText(text);
		return e;
	}

	private static Property parameter(String name, String value) {
		Property p = FlowFactory.eINSTANCE.createProperty();
		p.setName(name);
		p.setValue(value);
		return p;
	}
}
