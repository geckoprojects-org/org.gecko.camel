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
package org.eclipse.fennec.camel.catalog.resolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.felix.resolver.Logger;
import org.apache.felix.resolver.ResolverImpl;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Catalog;
import org.eclipse.fennec.camel.catalog.CatalogPackage;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.TargetPlatform;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Reason;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Request;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Resolution;
import org.eclipse.fennec.camel.catalog.resolver.CatalogResolver.Resolved;
import org.eclipse.fennec.camel.catalog.scanner.Inventory;
import org.eclipse.fennec.camel.catalog.scanner.LocalRepository;
import org.eclipse.fennec.camel.flow.Choice;
import org.eclipse.fennec.camel.flow.DataFormatRef;
import org.eclipse.fennec.camel.flow.Endpoint;
import org.eclipse.fennec.camel.flow.Expression;
import org.eclipse.fennec.camel.flow.Flow;
import org.eclipse.fennec.camel.flow.FlowFactory;
import org.eclipse.fennec.camel.flow.Log;
import org.eclipse.fennec.camel.flow.Marshal;
import org.eclipse.fennec.camel.flow.ModelRef;
import org.eclipse.fennec.camel.flow.Property;
import org.eclipse.fennec.camel.flow.Route;
import org.eclipse.fennec.camel.flow.SetBody;
import org.eclipse.fennec.camel.flow.SetHeader;
import org.eclipse.fennec.camel.flow.To;
import org.eclipse.fennec.camel.flow.Unmarshal;
import org.eclipse.fennec.camel.flow.When;
import org.eclipse.fennec.camel.flow.io.FlowXmi;
import org.eclipse.fennec.camel.flow.requirement.FunctionalRequirement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.osgi.resource.Requirement;
import org.osgi.resource.Resource;
import org.osgi.resource.Wire;
import org.osgi.resource.Wiring;
import org.osgi.service.resolver.ResolutionException;
import org.osgi.service.resolver.ResolveContext;
import org.osgi.service.resolver.Resolver;

/**
 * Resolves flows against the release catalog (built by the scanner from the release gate).
 */
class CatalogResolverTest {

	/** Component bundles of the catalog that the prototype flows do not use. */
	private static final Set<String> UNUSED = Set.of("camel-ftp", "camel-minio", "camel-jackson");

	private static Catalog catalog;
	private static Inventory inventory;
	private static Path flowsDir;
	private static String catalogDigest;
	private final CatalogResolver resolver = new FelixCatalogResolver();

	@BeforeAll
	static void loadCatalog() throws Exception {
		Path dir = Path.of(System.getProperty("catalog.dir"));
		ResourceSet rs = new ResourceSetImpl();
		rs.getPackageRegistry().put(CatalogPackage.eNS_URI, CatalogPackage.eINSTANCE);
		rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("catalog", new XMIResourceFactoryImpl());
		catalog = (Catalog) rs.getResource(URI.createFileURI(dir.resolve("camel-4.18.4.catalog").toString()), true)
				.getContents().get(0);
		inventory = Inventory.read(dir.resolve("inventory.tsv"));
		catalogDigest = LocalRepository.sha256(dir.resolve("camel-4.18.4.catalog"));
		flowsDir = Path.of(System.getProperty("flows.dir"));
		Files.createDirectories(flowsDir);
	}

	private static TargetPlatform platform(String name) {
		return catalog.getPlatforms().stream().filter(p -> p.getName().equals(name)).findFirst().orElseThrow();
	}

	/** timer -> setBody(simple) -> kafka */
	private static Flow kafkaFlow() {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("timer-to-kafka");
		flow.setVersion("1.0.0");
		Route route = f.createRoute();
		route.setId("produce");
		route.setFrom(endpoint("timer", "tick"));
		SetBody body = f.createSetBody();
		body.setExpression(expression("simple", "tick ${date:now}"));
		route.getSteps().add(body);
		To to = f.createTo();
		to.setEndpoint(endpoint("kafka", "ticks"));
		route.getSteps().add(to);
		flow.getRoutes().add(route);
		return flow;
	}

	/** timer -> kafka and paho-mqtt5 -> log */
	private static Flow kafkaAndMqttFlow() {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = kafkaFlow();
		flow.setId("kafka-and-mqtt");
		Route route = f.createRoute();
		route.setId("listen");
		route.setFrom(endpoint("paho-mqtt5", "sensors/#"));
		Log log = f.createLog();
		log.setMessage("${body}");
		route.getSteps().add(log);
		To to = f.createTo();
		to.setEndpoint(endpoint("log", "sensors"));
		route.getSteps().add(to);
		flow.getRoutes().add(route);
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

	private Resolution resolve(Flow flow, String platform) {
		return resolver.resolve(Request.of(catalog, platform(platform), flow));
	}

	private static Set<String> bsns(Resolution r) {
		return r.artifacts().stream().map(a -> a.artifact().getBsn()).collect(Collectors.toCollection(TreeSet::new));
	}

	private static Reason reason(Resolution r, String bsn) {
		return r.artifacts().stream().filter(a -> bsn.equals(a.artifact().getBsn())).map(Resolved::reason).findFirst()
				.orElse(null);
	}

	private static Resolved resolved(Resolution r, String bsn) {
		return r.artifacts().stream().filter(a -> bsn.equals(a.artifact().getBsn())).findFirst()
				.orElseThrow(() -> new AssertionError(bsn + " not resolved"));
	}

	private static String because(Resolution r, String bsn) {
		return String.join("\n", resolved(r, bsn).because());
	}

	private static Artifact artifact(Resolution r, String bsn) {
		return resolved(r, bsn).artifact();
	}

	private static void write(Resolution r, String name) throws Exception {
		String report = FeatureWriter.report(r);
		System.out.println(report);
		Files.writeString(flowsDir.resolve(name + ".txt"), report, StandardCharsets.UTF_8);
		if (r.isResolved()) {
			Files.writeString(flowsDir.resolve(name + ".json"), FeatureWriter.feature(r, catalogDigest), StandardCharsets.UTF_8);
		}
	}

	/**
	 * Negative check: what the flow does not use is not in the result.
	 */
	private static void assertUnusedAbsent(Resolution r) {
		Set<String> bsns = bsns(r);
		for (String unused : UNUSED) {
			assertFalse(bsns.contains(unused), unused + " must not be resolved for " + r.request().name());
		}
		Set<String> twins = r.artifacts().stream()
				.flatMap(a -> catalog.getComponents().stream().filter(t -> t.getArtifact() == a.artifact()))
				.map(ComponentTwin::getName).collect(Collectors.toSet());
		for (String scheme : List.of("ftp", "ftps", "sftp", "minio", "jackson")) {
			assertFalse(twins.contains(scheme), scheme + " must not be in the feature of " + r.request().name());
		}
	}

	/**
	 * The demo flow of the container: produces a tick per second to Redpanda (zstd) and consumes it back
	 * into the log. The log step is Camel core (no camel-log component).
	 */
	static Flow kafkaRoundTrip() {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("kafka-roundtrip");
		flow.setVersion("1.0.0");
		flow.setName("Kafka round trip");
		Property brokers = f.createProperty();
		brokers.setName("kafka.brokers");
		brokers.setValue("localhost:29092");
		flow.getProperties().add(brokers);

		Route produce = f.createRoute();
		produce.setId("produce");
		Endpoint timer = endpoint("timer", "tick");
		timer.getParameters().add(parameter("period", "1000"));
		// the timer sets CamelTimerCounter only with its metadata
		timer.getParameters().add(parameter("includeMetadata", "true"));
		produce.setFrom(timer);
		SetBody body = f.createSetBody();
		body.setExpression(expression("simple", "tick ${exchangeProperty.CamelTimerCounter}"));
		produce.getSteps().add(body);
		To to = f.createTo();
		to.setEndpoint(endpoint("kafka", "fennec-demo"));
		to.getEndpoint().getParameters().add(parameter("brokers", "{{kafka.brokers}}"));
		to.getEndpoint().getParameters().add(parameter("compressionCodec", "zstd"));
		produce.getSteps().add(to);
		flow.getRoutes().add(produce);

		Route consume = f.createRoute();
		consume.setId("consume");
		Endpoint from = endpoint("kafka", "fennec-demo");
		from.getParameters().add(parameter("brokers", "{{kafka.brokers}}"));
		from.getParameters().add(parameter("groupId", "fennec-demo"));
		from.getParameters().add(parameter("autoOffsetReset", "earliest"));
		consume.setFrom(from);
		Log log = f.createLog();
		log.setMessage("consumed ${body}");
		consume.getSteps().add(log);
		flow.getRoutes().add(consume);
		return flow;
	}

	static final String ADDRESSBOOK = "http://example.de/person/1.0";

	/**
	 * Persons of the addressbook model over Kafka in EMF binary: the producer reads a person from XMI
	 * text (its last name carries the timer counter), the consumer gets the generated Person back.
	 */
	static Flow personRoundTrip() {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("person-roundtrip");
		flow.setVersion("1.0.0");
		flow.setName("Addressbook persons over Kafka");
		Property brokers = f.createProperty();
		brokers.setName("kafka.brokers");
		brokers.setValue("localhost:29092");
		flow.getProperties().add(brokers);

		Route produce = f.createRoute();
		produce.setId("produce");
		Endpoint timer = endpoint("timer", "person");
		timer.getParameters().add(parameter("period", "1000"));
		timer.getParameters().add(parameter("includeMetadata", "true"));
		produce.setFrom(timer);
		SetBody body = f.createSetBody();
		body.setExpression(expression("simple", "<ab:Person xmi:version=\"2.0\" xmlns:xmi=\"http://www.omg.org/XMI\""
				+ " xmlns:ab=\"" + ADDRESSBOOK + "\" firstName=\"Emil\" lastName=\"Tester ${exchangeProperty.CamelTimerCounter}\"/>"));
		produce.getSteps().add(body);
		Unmarshal fromXmi = f.createUnmarshal();
		fromXmi.setDataFormat(emf("xmi"));
		produce.getSteps().add(fromXmi);
		Marshal toBinary = f.createMarshal();
		toBinary.setDataFormat(emf("binary"));
		produce.getSteps().add(toBinary);
		To to = f.createTo();
		to.setEndpoint(endpoint("kafka", "fennec-persons"));
		to.getEndpoint().getParameters().add(parameter("brokers", "{{kafka.brokers}}"));
		to.getEndpoint().getParameters().add(parameter("valueSerializer", "org.apache.kafka.common.serialization.ByteArraySerializer"));
		produce.getSteps().add(to);
		flow.getRoutes().add(produce);

		Route consume = f.createRoute();
		consume.setId("consume");
		Endpoint from = endpoint("kafka", "fennec-persons");
		from.getParameters().add(parameter("brokers", "{{kafka.brokers}}"));
		from.getParameters().add(parameter("groupId", "fennec-persons"));
		from.getParameters().add(parameter("autoOffsetReset", "earliest"));
		from.getParameters().add(parameter("valueDeserializer", "org.apache.kafka.common.serialization.ByteArrayDeserializer"));
		consume.setFrom(from);
		Unmarshal fromBinary = f.createUnmarshal();
		fromBinary.setDataFormat(emf("binary"));
		consume.getSteps().add(fromBinary);
		Log log = f.createLog();
		log.setMessage("received ${body}");
		consume.getSteps().add(log);
		flow.getRoutes().add(consume);
		return flow;
	}

	static final String CONTACT = "http://example.de/contact/1.0";

	/**
	 * The example flow of the M2X components: random addressbook persons (demo:person, a quarter with a
	 * broken e-mail address) go over Kafka in EMF binary; the consumer transforms each into a contact
	 * card (QVT-O), checks the card against the rules (Complete OCL) and makes a vCard of the valid
	 * ones (M2T). Transformation, rules and template are properties of the flow, from examples/ of the
	 * contact model.
	 */
	static Flow personVCard() throws IOException {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("person-vcard");
		flow.setVersion("1.0.0");
		flow.setName("Persons to vCards");
		flow.setDescription("Random persons over Kafka, transformed into contact cards, checked against rules, written as vCards");
		Path examples = Path.of(System.getProperty("examples.dir"));
		flow.getProperties().add(parameter("kafka.brokers", "localhost:29092"));
		flow.getProperties().add(parameter("person2card", Files.readString(examples.resolve("Person2Card.qvto"))));
		flow.getProperties().add(parameter("card-rules", Files.readString(examples.resolve("card.ocl"))));
		flow.getProperties().add(parameter("vcard", Files.readString(examples.resolve("vcard.mtl"))));

		Route produce = f.createRoute();
		produce.setId("produce");
		Endpoint timer = endpoint("timer", "person");
		timer.getParameters().add(parameter("period", "1000"));
		produce.setFrom(timer);
		To person = f.createTo();
		person.setEndpoint(endpoint("demo", "person"));
		person.getEndpoint().getParameters().add(parameter("invalidPercent", "25"));
		produce.getSteps().add(person);
		Marshal toBinary = f.createMarshal();
		toBinary.setDataFormat(emf("binary"));
		produce.getSteps().add(toBinary);
		To kafka = f.createTo();
		kafka.setEndpoint(endpoint("kafka", "fennec-person-vcard"));
		kafka.getEndpoint().getParameters().add(parameter("brokers", "{{kafka.brokers}}"));
		kafka.getEndpoint().getParameters().add(parameter("valueSerializer", "org.apache.kafka.common.serialization.ByteArraySerializer"));
		produce.getSteps().add(kafka);
		flow.getRoutes().add(produce);

		Route consume = f.createRoute();
		consume.setId("consume");
		Endpoint from = endpoint("kafka", "fennec-person-vcard");
		from.getParameters().add(parameter("brokers", "{{kafka.brokers}}"));
		from.getParameters().add(parameter("groupId", "fennec-person-vcard"));
		from.getParameters().add(parameter("autoOffsetReset", "earliest"));
		from.getParameters().add(parameter("valueDeserializer", "org.apache.kafka.common.serialization.ByteArrayDeserializer"));
		consume.setFrom(from);
		Unmarshal fromBinary = f.createUnmarshal();
		fromBinary.setDataFormat(emf("binary"));
		consume.getSteps().add(fromBinary);
		consume.getSteps().add(to("qvto", "Person2Card", "source", "property:person2card",
				FunctionalRequirement.MODEL_PROPERTY, ADDRESSBOOK + "," + CONTACT));
		consume.getSteps().add(to("ocl", "card-rules", FunctionalRequirement.MODEL_PROPERTY, CONTACT));
		// the language ocl: the name for the log (simple would need the bean language for body.formattedName)
		SetHeader name = f.createSetHeader();
		name.setName("CardName");
		name.setExpression(expression("ocl", "self.formattedName"));
		consume.getSteps().add(name);
		Choice valid = f.createChoice();
		When when = f.createWhen();
		when.setPredicate(expression("simple", "${header.CamelOclValid}"));
		when.getSteps().add(to("m2t", "vcard", FunctionalRequirement.MODEL_PROPERTY, CONTACT));
		Log vcard = f.createLog();
		vcard.setMessage("vCard\n${body}");
		when.getSteps().add(vcard);
		valid.getWhens().add(when);
		Log rejected = f.createLog();
		rejected.setMessage("rejected ${header.CardName}: ${header.CamelOclDiagnostics}");
		rejected.setLevel("WARN");
		valid.getOtherwise().add(rejected);
		consume.getSteps().add(valid);
		flow.getRoutes().add(consume);
		return flow;
	}

	/**
	 * The example flow of the persistence component: random addressbook persons become contact cards
	 * (QVT-O) and are stored in the repository cards (Fennec Persistence, JPA on H2); a second route
	 * counts the stored cards. The repository itself is configured by the runtime, not by the flow.
	 */
	static Flow personStore() throws IOException {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("person-store");
		flow.setVersion("1.0.0");
		flow.setName("Persons stored as cards");
		flow.setDescription("Random persons transformed into contact cards and stored in a repository");
		Path examples = Path.of(System.getProperty("examples.dir"));
		flow.getProperties().add(parameter("person2card", Files.readString(examples.resolve("Person2Card.qvto"))));

		Route store = f.createRoute();
		store.setId("store");
		Endpoint timer = endpoint("timer", "person");
		timer.getParameters().add(parameter("period", "1000"));
		store.setFrom(timer);
		store.getSteps().add(to("demo", "person"));
		store.getSteps().add(to("qvto", "Person2Card", "source", "property:person2card",
				FunctionalRequirement.MODEL_PROPERTY, ADDRESSBOOK + "," + CONTACT));
		store.getSteps().add(to("emf-repo", "cards", "operation", "save", FunctionalRequirement.MODEL_PROPERTY, CONTACT));
		// the id the repository assigned, read with the language ocl
		SetHeader id = f.createSetHeader();
		id.setName("CardId");
		id.setExpression(expression("ocl", "self.id"));
		store.getSteps().add(id);
		Log stored = f.createLog();
		stored.setMessage("stored card ${header.CardId}");
		store.getSteps().add(stored);
		flow.getRoutes().add(store);

		Route count = f.createRoute();
		count.setId("count");
		Endpoint every = endpoint("timer", "count");
		every.getParameters().add(parameter("period", "5000"));
		count.setFrom(every);
		count.getSteps().add(to("emf-repo", "cards", "operation", "count", "eClass", "Card",
				FunctionalRequirement.MODEL_PROPERTY, CONTACT));
		Log total = f.createLog();
		total.setMessage("cards in the repository: ${body}");
		count.getSteps().add(total);
		flow.getRoutes().add(count);
		return flow;
	}

	@Test
	void personStore_resolvesTheRepositoryWithItsBackend() throws Exception {
		Flow flow = personStore();
		Resolution r = resolve(flow, "linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.camel.persistence"));
		for (String backend : List.of("org.eclipse.fennec.persistence.repository.jpa", "org.eclipse.fennec.persistence.eclipselink",
				"org.eclipse.daanse.jdbc.datasource.h2", "com.h2database", "org.objectweb.asm")) {
			// a companion of the component, or required by another bundle first: in the feature either way
			assertTrue(bsns(r).contains(backend), backend + " not in the feature");
		}
		RuntimeTemplates.Applied templates = RuntimeTemplates.of(catalog, flow);
		assertTrue(templates.isApplied(), templates.failure());
		assertEquals(List.of("daanse.jdbc.datasource.h2.DataSource~cards", "fennec.jpa.EORMMappingService~cards",
				"fennec.jpa.EMPersistenceUnit~cards", "fennec.repository.jpa~cards"),
				List.copyOf(templates.configurations().keySet()), "both endpoints share the repository cards");
		assertTrue(templates.configurations().get("fennec.jpa.EORMMappingService~cards").contains("(emf.nsURI=" + CONTACT + ")"),
				"the model of the endpoint");
		assertEquals(List.of("db.name", "db.user"), List.copyOf(templates.variables().keySet()));
		assertEquals(List.of("db.password"), List.copyOf(templates.secrets().keySet()));
		String json = FeatureWriter.feature(r, catalogDigest, FlowXmi.toFeatureXmi(flow), templates);
		assertTrue(json.contains("\"db.name\": null"), "a variable without default must be set by the launcher");
		assertTrue(json.contains("$[secret:db.password]"), "the secret stays a reference");
		Files.writeString(flowsDir.resolve("person-store.json"), json, StandardCharsets.UTF_8);
		Files.writeString(flowsDir.resolve("person-store.txt"), FeatureWriter.report(r, templates), StandardCharsets.UTF_8);
	}

	@Test
	void personStore_anUnknownBackendIsNamed() throws Exception {
		Flow flow = personStore();
		Endpoint save = ((To) flow.getRoutes().get(0).getSteps().stream().filter(To.class::isInstance)
				.filter(t -> "emf-repo".equals(((To) t).getEndpoint().getScheme())).findFirst().orElseThrow()).getEndpoint();
		save.getParameters().add(parameter(RuntimeTemplates.BACKEND, "postgres"));
		RuntimeTemplates.Applied templates = RuntimeTemplates.of(catalog, flow);
		assertFalse(templates.isApplied());
		assertTrue(templates.failure().contains("no template for backend postgres (h2)"), templates.failure());
	}

	@Test
	void flowsWithoutTemplates_getNone() throws Exception {
		assertTrue(RuntimeTemplates.of(catalog, personMessaging()).isEmpty());
	}

	/**
	 * The example flow of the messaging component (Gecko Messaging, in memory): random persons are
	 * published as XMI on the channel persons; a consumer turns each into a vCard (QVT-O, M2T) and
	 * publishes it on vcards, where a third route logs it. The messaging instance is configured by
	 * the runtime.
	 */
	static Flow personMessaging() throws IOException {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("person-messaging");
		flow.setVersion("1.0.0");
		flow.setName("Persons to vCards over OSGi Messaging");
		Path examples = Path.of(System.getProperty("examples.dir"));
		flow.getProperties().add(parameter("person2card", Files.readString(examples.resolve("Person2Card.qvto"))));
		flow.getProperties().add(parameter("vcard", Files.readString(examples.resolve("vcard.mtl"))));

		Route publish = f.createRoute();
		publish.setId("publish");
		Endpoint timer = endpoint("timer", "person");
		timer.getParameters().add(parameter("period", "1000"));
		publish.setFrom(timer);
		publish.getSteps().add(to("demo", "person"));
		Marshal toXmi = f.createMarshal();
		toXmi.setDataFormat(emf("xmi"));
		publish.getSteps().add(toXmi);
		publish.getSteps().add(to("messaging", "persons", "target", "demo"));
		flow.getRoutes().add(publish);

		Route convert = f.createRoute();
		convert.setId("convert");
		Endpoint persons = endpoint("messaging", "persons");
		persons.getParameters().add(parameter("target", "demo"));
		convert.setFrom(persons);
		Unmarshal fromXmi = f.createUnmarshal();
		fromXmi.setDataFormat(emf("xmi"));
		convert.getSteps().add(fromXmi);
		convert.getSteps().add(to("qvto", "Person2Card", "source", "property:person2card",
				FunctionalRequirement.MODEL_PROPERTY, ADDRESSBOOK + "," + CONTACT));
		convert.getSteps().add(to("m2t", "vcard", FunctionalRequirement.MODEL_PROPERTY, CONTACT));
		convert.getSteps().add(to("messaging", "vcards", "target", "demo"));
		flow.getRoutes().add(convert);

		Route print = f.createRoute();
		print.setId("print");
		Endpoint vcards = endpoint("messaging", "vcards");
		vcards.getParameters().add(parameter("target", "demo"));
		print.setFrom(vcards);
		Log log = f.createLog();
		log.setMessage("from ${header.CamelMessagingChannel}\n${bodyAs(String)}");
		print.getSteps().add(log);
		flow.getRoutes().add(print);
		return flow;
	}

	@Test
	void personMessaging_resolvesTheMessagingComponentWithTheInMemoryInstance() throws Exception {
		Flow flow = personMessaging();
		Resolution r = resolve(flow, "linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.camel.messaging"));
		assertTrue(bsns(r).contains("org.gecko.messaging.memory"), "the in-memory implementation is in the feature");
		String json = FeatureWriter.feature(r, catalogDigest, FlowXmi.toFeatureXmi(flow));
		Files.writeString(flowsDir.resolve("person-messaging.json"), json, StandardCharsets.UTF_8);
		Files.writeString(flowsDir.resolve("person-messaging.txt"), FeatureWriter.report(r), StandardCharsets.UTF_8);
	}

	/**
	 * The example flow of the ddsr component: every 10 s the contract BrokerCatalog is read from the
	 * DDSR broker (an operation the broker publishes about itself) and logged.
	 */
	static Flow contractLookup() {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("contract-lookup");
		flow.setVersion("1.0.0");
		flow.setName("A contract from DDSR");
		Route route = f.createRoute();
		route.setId("lookup");
		Endpoint timer = endpoint("timer", "lookup");
		timer.getParameters().add(parameter("period", "10000"));
		route.setFrom(timer);
		SetBody name = f.createSetBody();
		name.setExpression(expression("constant", "BrokerCatalog"));
		route.getSteps().add(name);
		route.getSteps().add(to("ddsr", "BrokerCatalog/getCatalogEntry", "arg.name", "${body}"));
		Log log = f.createLog();
		log.setMessage("contract ${body}");
		route.getSteps().add(log);
		flow.getRoutes().add(route);
		return flow;
	}

	@Test
	void contractLookup_resolvesTheDdsrClientAndItsTemplate() throws Exception {
		Flow flow = contractLookup();
		assertTrue(FunctionalRequirement.of(flow).stream()
				.anyMatch(q -> q.namespace().equals(FunctionalRequirement.LANGUAGE) && q.name().equals("simple")),
				"an arg. parameter is a simple expression");
		Resolution r = resolve(flow, "linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.camel.ddsr"));
		for (String bsn : List.of("org.eclipse.fennec.services.client.java", "org.eclipse.fennec.services.client.rest",
				"org.eclipse.osgitech.rest.client", "org.eclipse.osgitech.rest.sse")) {
			assertTrue(bsns(r).contains(bsn), bsn + " not in the feature");
		}
		// a pure client (#48): no HTTP server, no whiteboard
		for (String bsn : List.of("org.eclipse.osgitech.rest", "org.eclipse.osgitech.rest.servlet.whiteboard",
				"org.apache.felix.http.jetty12", "org.apache.felix.http.servlet-api", "org.osgi.service.servlet")) {
			assertFalse(bsns(r).contains(bsn), bsn + " in the feature");
		}
		RuntimeTemplates.Applied templates = RuntimeTemplates.of(catalog, flow);
		assertTrue(templates.isApplied(), templates.failure());
		assertEquals(List.of("org.eclipse.fennec.services.client.rest", "org.eclipse.fennec.services.client.rest.events",
				"org.eclipse.fennec.services.client"), List.copyOf(templates.configurations().keySet()));
		assertEquals(List.of("ddsr.url"), List.copyOf(templates.variables().keySet()));
		String xmi = FlowXmi.toFeatureXmi(flow);
		assertTrue(xmi.contains("name=\"arg.name\" value=\"$simple{body}\""), "the argument in the syntax of a feature");
		String json = FeatureWriter.feature(r, catalogDigest, xmi, templates);
		assertTrue(json.replace(" ", "").contains("\"broker.url\":\"${ddsr.url}\""), "the broker is a variable of the feature");
		Files.writeString(flowsDir.resolve("contract-lookup.json"), json, StandardCharsets.UTF_8);
		Files.writeString(flowsDir.resolve("contract-lookup.txt"), FeatureWriter.report(r, templates), StandardCharsets.UTF_8);
	}

	/** One executor runs person-store and person-messaging: one resolve, one feature on top of the base. */
	@Test
	void executor_resolvesAllItsFlowsAsOneFeature() throws Exception {
		List<Flow> flows = List.of(personStore(), personMessaging());
		Request request = Request.of(catalog, platform("linux-x86_64"), "demo-executor", "3", flows);
		Resolution r = resolver.resolve(request);
		assertTrue(r.isResolved(), r.failure());
		for (Flow flow : flows) {
			Resolution alone = resolve(flow, "linux-x86_64");
			assertTrue(bsns(r).containsAll(bsns(alone)), "the union covers " + flow.getId());
		}
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.camel.persistence"));
		assertTrue(because(r, "org.eclipse.fennec.camel.persistence").contains("flow person-store, route store"),
				"the reason names the flow");
		assertTrue(because(r, "org.eclipse.fennec.camel.messaging").contains("flow person-messaging, route"),
				"the reason names the flow");
		assertTrue(because(r, "org.eclipse.fennec.camel.qvto").contains("flow person-store")
				&& because(r, "org.eclipse.fennec.camel.qvto").contains("flow person-messaging"), "both flows use qvto");

		RuntimeTemplates.Applied templates = RuntimeTemplates.of(catalog, flows);
		assertTrue(templates.isApplied(), templates.failure());
		assertEquals(RuntimeTemplates.of(catalog, personStore()).configurations(), templates.configurations());
		Map<String, String> xmi = new LinkedHashMap<>();
		for (Flow flow : flows) {
			xmi.put(flow.getId(), FlowXmi.toFeatureXmi(flow));
		}
		String json = FeatureWriter.feature(r, FeatureWriter.Content.executor("org.iwoms.flow:demo-executor:3", catalogDigest,
				xmi, templates));
		assertTrue(json.contains("\"id\": \"org.iwoms.flow:demo-executor:3\""));
		assertTrue(json.contains("\"complete\": false"), "on top of the base feature");
		assertTrue(json.contains("\"" + FeatureWriter.EXECUTOR_PID + "~person-store\": {"));
		assertTrue(json.contains("\"" + FeatureWriter.EXECUTOR_PID + "~person-messaging\": {"));
		assertTrue(json.contains("\"fennec.repository.jpa~cards\""));
		assertFalse(json.contains("launch-framework"), "the launcher started the framework with the base");
		for (Resolved platform : r.artifacts().stream().filter(a -> a.reason() == Reason.PLATFORM).toList()) {
			assertFalse(json.contains("\"" + FeatureWriter.id(platform.artifact()) + "\""), platform.artifact().getBsn());
		}
		assertTrue(json.contains("\"" + FeatureWriter.id(artifact(r, "org.eclipse.fennec.camel.messaging")) + "\""));
		Files.writeString(flowsDir.resolve("demo-executor.json"), json, StandardCharsets.UTF_8);
		Files.writeString(flowsDir.resolve("demo-executor.txt"), FeatureWriter.report(r, templates), StandardCharsets.UTF_8);
	}

	/** A flow that only needs timer and log: it ticks. */
	static Flow ticker() {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("ticker");
		flow.setVersion("1.0.0");
		flow.setName("Ticks");
		Route route = f.createRoute();
		route.setId("tick");
		Endpoint timer = endpoint("timer", "tick");
		timer.getParameters().add(parameter("period", "500"));
		route.setFrom(timer);
		Log log = f.createLog();
		log.setMessage("tick ${header.CamelTimerCounter}");
		route.getSteps().add(log);
		flow.getRoutes().add(route);
		return flow;
	}

	/** A flow with bundles of its own (demo component, addressbook model): random persons. */
	static Flow persons(String version, String message) {
		FlowFactory f = FlowFactory.eINSTANCE;
		Flow flow = f.createFlow();
		flow.setId("persons");
		flow.setVersion(version);
		flow.setName("Random persons");
		Route route = f.createRoute();
		route.setId("person");
		Endpoint timer = endpoint("timer", "person");
		timer.getParameters().add(parameter("period", "500"));
		route.setFrom(timer);
		To person = f.createTo();
		person.setEndpoint(endpoint("demo", "person"));
		route.getSteps().add(person);
		Log log = f.createLog();
		log.setMessage(message);
		route.getSteps().add(log);
		flow.getRoutes().add(route);
		return flow;
	}

	/**
	 * The states of an executor across updates, for the test of the deployer in the executor
	 * runtime (org.eclipse.fennec.camel.flow.deployer.tests): executor-update-1 runs ticker, 2 adds
	 * persons (bundles of its own), 3 changes persons only (new version 1.0.1), 4 removes persons.
	 */
	@Test
	void executor_theStatesOfAnUpdate() throws Exception {
		List<List<Flow>> states = List.of(List.of(ticker()), List.of(ticker(), persons("1.0.0", "person ${body}")),
				List.of(ticker(), persons("1.0.1", "changed person ${body}")), List.of(ticker()));
		Set<String> tickerBundles = null;
		for (int i = 0; i < states.size(); i++) {
			List<Flow> flows = states.get(i);
			String version = "1.0." + (i + 1);
			Resolution r = resolver.resolve(Request.of(catalog, platform("linux-x86_64"), "update-test", version, flows));
			assertTrue(r.isResolved(), r.failure());
			Set<String> beyond = r.artifacts().stream().filter(a -> a.reason() != Reason.PLATFORM)
					.map(a -> a.artifact().getBsn()).collect(Collectors.toSet());
			if (tickerBundles == null) {
				tickerBundles = beyond;
			}
			assertTrue(beyond.containsAll(tickerBundles), "the bundles of ticker stay in " + version);
			assertEquals(flows.size() == 2, beyond.contains("org.eclipse.fennec.camel.demo"), version);
			Map<String, String> xmi = new LinkedHashMap<>();
			for (Flow flow : flows) {
				xmi.put(flow.getId(), FlowXmi.toFeatureXmi(flow));
			}
			String json = FeatureWriter.feature(r, FeatureWriter.Content.executor(
					"org.geckoprojects.camel.executor:update-test:" + version, catalogDigest, xmi,
					RuntimeTemplates.of(catalog, flows)));
			Files.writeString(flowsDir.resolve("executor-update-" + (i + 1) + ".json"), json, StandardCharsets.UTF_8);
		}
	}

	@Test
	void executor_twoFlowsWithTheSameIdAreRefused() throws Exception {
		assertThrows(IllegalArgumentException.class, () -> Request.of(catalog, platform("linux-x86_64"), "e", "1",
				List.of(personMessaging(), personMessaging())));
	}

	@Test
	void executor_aRepositoryConfiguredDifferentlyByTwoFlowsIsNamed() throws Exception {
		Flow other = personStore();
		other.setId("person-store-2");
		for (Route route : other.getRoutes()) {
			for (Object step : route.getSteps()) {
				if (step instanceof To to && "emf-repo".equals(to.getEndpoint().getScheme())) {
					to.getEndpoint().getParameters().stream().filter(p -> FunctionalRequirement.MODEL_PROPERTY.equals(p.getName()))
							.forEach(p -> p.setValue(ADDRESSBOOK));
				}
			}
		}
		RuntimeTemplates.Applied templates = RuntimeTemplates.of(catalog, List.of(personStore(), other));
		assertFalse(templates.isApplied());
		assertTrue(templates.failure().startsWith("flow person-store-2, emf-repo:cards"), templates.failure());
	}

	private static To to(String scheme, String path, String... parameters) {
		To to = FlowFactory.eINSTANCE.createTo();
		to.setEndpoint(endpoint(scheme, path));
		for (int i = 0; i < parameters.length; i += 2) {
			to.getEndpoint().getParameters().add(parameter(parameters[i], parameters[i + 1]));
		}
		return to;
	}

	@Test
	void personVCard_resolvesTheM2xComponentsAndBothModels() throws Exception {
		Flow flow = personVCard();
		List<String> requirements = FunctionalRequirement.of(flow).stream().map(q -> q.namespace() + "/" + q.name()).toList();
		for (String expected : List.of("camel.component/timer", "camel.component/demo", "camel.dataformat/emf",
				"camel.component/kafka", "camel.component/qvto", "camel.component/ocl", "camel.component/m2t",
				"camel.language/simple", "camel.language/ocl", FunctionalRequirement.MODEL + "/" + ADDRESSBOOK,
				FunctionalRequirement.MODEL + "/" + CONTACT)) {
			assertTrue(requirements.contains(expected), expected + " not in " + requirements);
		}
		Resolution r = resolve(flow, "linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		for (String bsn : List.of("org.eclipse.fennec.camel.demo", "org.eclipse.fennec.camel.qvto",
				"org.eclipse.fennec.camel.ocl", "org.eclipse.fennec.camel.m2t", "org.eclipse.fennec.demo.model",
				"org.eclipse.fennec.demo.contact")) {
			assertEquals(Reason.FUNCTIONAL, reason(r, bsn), bsn);
		}
		for (String engine : List.of("org.eclipse.fennec.m2x.qvto.engine", "org.eclipse.fennec.m2x.ocl.engine",
				"org.eclipse.fennec.m2x.m2t.engine")) {
			assertTrue(bsns(r).contains(engine), engine + " not in the feature");
		}
		String json = FeatureWriter.feature(r, catalogDigest, FlowXmi.toFeatureXmi(flow));
		Files.writeString(flowsDir.resolve("person-vcard.json"), json, StandardCharsets.UTF_8);
		Files.writeString(flowsDir.resolve("person-vcard.txt"), FeatureWriter.report(r), StandardCharsets.UTF_8);
	}

	private static DataFormatRef emf(String format) {
		DataFormatRef ref = FlowFactory.eINSTANCE.createDataFormatRef();
		ref.setName("emf");
		ref.getProperties().add(parameter("format", format));
		ref.getProperties().add(parameter(FunctionalRequirement.MODEL_PROPERTY, ADDRESSBOOK));
		return ref;
	}

	@Test
	void personRoundTrip_requiresDataFormatAndModel() throws Exception {
		Flow flow = personRoundTrip();
		assertEquals(List.of("camel.component/timer", "camel.language/simple", "camel.dataformat/emf",
				FunctionalRequirement.MODEL + "/" + ADDRESSBOOK, "camel.component/kafka"),
				FunctionalRequirement.of(flow).stream().map(q -> q.namespace() + "/" + q.name()).toList());
		Resolution r = resolve(flow, "linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.camel.emf"));
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.demo.model"));
		String json = FeatureWriter.feature(r, catalogDigest, FlowXmi.toFeatureXmi(flow));
		assertTrue(json.contains("\"org.eclipse.fennec.camel.flow.executor~person-roundtrip\""), json);
		Files.writeString(flowsDir.resolve("person-roundtrip.json"), json, StandardCharsets.UTF_8);
		Files.writeString(flowsDir.resolve("person-roundtrip.txt"), FeatureWriter.report(r), StandardCharsets.UTF_8);
	}

	@Test
	void modelWithoutProvider_isNotResolved() throws Exception {
		Flow flow = personRoundTrip();
		flow.getRoutes().get(1).getSteps().stream().filter(Unmarshal.class::isInstance).map(Unmarshal.class::cast)
				.forEach(u -> u.getDataFormat().getProperties().stream()
						.filter(p -> FunctionalRequirement.MODEL_PROPERTY.equals(p.getName()))
						.forEach(p -> p.setValue("http://example.org/unknown")));
		Resolution r = resolve(flow, "linux-x86_64");
		assertFalse(r.isResolved());
		assertTrue(r.failure().contains("http://example.org/unknown"), r.failure());
	}

	@Test
	void flowModels_areRequiredAndResolved() throws Exception {
		Flow flow = kafkaRoundTrip();
		flow.getModels().add(model(ADDRESSBOOK));
		FunctionalRequirement model = FunctionalRequirement.of(flow).stream()
				.filter(q -> FunctionalRequirement.MODEL.equals(q.namespace())).findFirst().orElseThrow();
		assertEquals(new FunctionalRequirement(FunctionalRequirement.MODEL, ADDRESSBOOK, "flow, models"), model);
		Resolution r = resolve(flow, "linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.demo.model"));
		String json = FeatureWriter.feature(r, catalogDigest, FlowXmi.toFeatureXmi(flow));
		assertTrue(json.contains("nsURI=\\\"" + ADDRESSBOOK), "the flow XMI in the feature lost its models: " + json);
	}

	@Test
	void flowModels_alsoNamedByADataFormat_areRequiredOnce() throws Exception {
		Flow flow = personRoundTrip();
		flow.getModels().add(model(ADDRESSBOOK));
		flow.getModels().add(model(" "));
		List<FunctionalRequirement> models = FunctionalRequirement.of(flow).stream()
				.filter(q -> FunctionalRequirement.MODEL.equals(q.namespace())).toList();
		assertEquals(1, models.size(), models.toString());
		assertTrue(models.get(0).usage().startsWith("route "), "the first usage is kept: " + models);
	}

	@Test
	void flowModels_withoutProvider_areNotResolved() throws Exception {
		Flow flow = kafkaRoundTrip();
		flow.getModels().add(model("http://example.org/unknown/model"));
		Resolution r = resolve(flow, "linux-x86_64");
		assertFalse(r.isResolved());
		assertTrue(r.failure().contains("http://example.org/unknown/model"), r.failure());
		assertTrue(resolver.resolve(Request.of(catalog, platform("linux-x86_64"), flow).withRuntimeModels()).isResolved(),
				"a model of the flow can be provided by the runtime");
	}

	private static ModelRef model(String nsURI) {
		ModelRef ref = FlowFactory.eINSTANCE.createModelRef();
		ref.setNsURI(nsURI);
		return ref;
	}

	@Test
	void runtimeModels_areExternalNotResolved() throws Exception {
		Flow flow = personRoundTrip();
		Resolution r = resolver.resolve(Request.of(catalog, platform("linux-x86_64"), flow).withRuntimeModels());
		assertTrue(r.isResolved(), r.failure());
		assertFalse(bsns(r).contains("org.eclipse.fennec.demo.model"), "the model bundle came from the catalog");
		assertEquals(Reason.FUNCTIONAL, reason(r, "org.eclipse.fennec.camel.emf"));
		assertEquals(List.of(FunctionalRequirement.MODEL + "/" + ADDRESSBOOK),
				r.external().stream().map(q -> q.namespace() + "/" + q.name()).toList());
		String report = FeatureWriter.report(r);
		assertTrue(report.contains("(models provided by the runtime)"), report);
		assertTrue(report.contains("EXTERNAL     " + FunctionalRequirement.MODEL + " " + ADDRESSBOOK), report);
		String json = FeatureWriter.feature(r, catalogDigest, FlowXmi.toFeatureXmi(flow));
		assertFalse(json.contains("org.eclipse.fennec.demo.model"), json);
		assertTrue(json.contains("\"org.eclipse.fennec.camel.flow.executor~person-roundtrip\""), json);
		Files.writeString(flowsDir.resolve("person-roundtrip-runtime-models.txt"), report, StandardCharsets.UTF_8);
	}

	@Test
	void runtimeModels_unknownToTheCatalog() throws Exception {
		Flow flow = personRoundTrip();
		flow.getRoutes().get(1).getSteps().stream().filter(Unmarshal.class::isInstance).map(Unmarshal.class::cast)
				.forEach(u -> u.getDataFormat().getProperties().stream()
						.filter(p -> FunctionalRequirement.MODEL_PROPERTY.equals(p.getName()))
						.forEach(p -> p.setValue("http://example.org/atlas/order/1.0")));
		Request request = Request.of(catalog, platform("linux-x86_64"), flow);
		assertTrue(request.external().isEmpty(), "external without runtime models");
		Resolution r = resolver.resolve(request.withRuntimeModels().withoutOptional());
		assertTrue(r.isResolved(), r.failure());
		assertTrue(r.request().runtimeModels() && !r.request().resolveOptional(), "a with* lost a switch");
		assertEquals(List.of(ADDRESSBOOK, "http://example.org/atlas/order/1.0"),
				r.external().stream().map(FunctionalRequirement::name).toList());
	}

	private static Property parameter(String name, String value) {
		Property p = FlowFactory.eINSTANCE.createProperty();
		p.setName(name);
		p.setValue(value);
		return p;
	}

	@Test
	void kafkaRoundTrip_featureCarriesTheFlow() throws Exception {
		Flow flow = kafkaRoundTrip();
		Resolution r = resolve(flow, "linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertFalse(bsns(r).contains("camel-log"), "the log step is Camel core");
		assertEquals(Reason.PLATFORM, reason(r, "org.eclipse.fennec.camel.flow.executor"));
		String json = FeatureWriter.feature(r, catalogDigest, FlowXmi.toFeatureXmi(flow));
		assertTrue(json.contains("\"org.eclipse.fennec.camel.flow.executor~kafka-roundtrip\""), json);
		Files.writeString(flowsDir.resolve("kafka-roundtrip.json"), json, StandardCharsets.UTF_8);
		Files.writeString(flowsDir.resolve("kafka-roundtrip.txt"), FeatureWriter.report(r), StandardCharsets.UTF_8);
	}

	@Test
	void featureNamedAfterFlowVersionAndRecordsCatalog() throws Exception {
		Resolution r = resolve(kafkaFlow(), "linux-x86_64");
		String json = FeatureWriter.feature(r, catalogDigest);
		assertTrue(json.contains("\"id\": \"org.geckoprojects.camel.flow:timer-to-kafka:1.0.0\""), json);
		assertTrue(json.contains("\"fennec-catalog\""));
		assertTrue(json.contains("\"version\": \"" + catalog.getVersion() + "\""));
		assertTrue(json.contains("\"sha256\": \"" + catalogDigest + "\""));
	}

	@Test
	void flowRequirements() {
		assertEquals(List.of("camel.component/timer", "camel.language/simple", "camel.component/kafka"),
				FunctionalRequirement.of(kafkaFlow()).stream().map(q -> q.namespace() + "/" + q.name()).toList());
	}

	@Test
	void kafkaFlow_resolvesWithCompressionLibraries() throws Exception {
		Resolution r = resolve(kafkaFlow(), "linux-x86_64");
		write(r, "timer-to-kafka.linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertEquals(Reason.FUNCTIONAL, reason(r, "camel-kafka"));
		assertEquals(Reason.FUNCTIONAL, reason(r, "camel-timer"));
		assertEquals(Reason.PLATFORM, reason(r, "camel-core-languages"), "simple is in the base");
		for (String bsn : List.of("org.apache.kafka.clients", "com.github.luben.zstd-jni", "org.xerial.snappy.snappy-java")) {
			assertTrue(bsns(r).contains(bsn), bsn + " missing");
		}
		assertUnusedAbsent(r);
	}

	@Test
	void kafkaFlow_resolvesForThePi() throws Exception {
		Resolution r = resolve(kafkaFlow(), "linux-aarch64");
		write(r, "timer-to-kafka.linux-aarch64");
		assertTrue(r.isResolved(), r.failure());
		assertTrue(bsns(r).contains("com.github.luben.zstd-jni"), "zstd-jni has native code for aarch64");
	}

	/** The portal's way: any Resolver service behind the catalog resolver, here Felix wrapped and counted. */
	@Test
	void anyResolverServiceResolvesTheSame() throws Exception {
		Resolver felix = new ResolverImpl(new Logger(Logger.LOG_ERROR));
		AtomicInteger calls = new AtomicInteger();
		Resolver service = new Resolver() {
			@Override
			public Map<Resource, List<Wire>> resolve(ResolveContext context) throws ResolutionException {
				calls.incrementAndGet();
				return felix.resolve(context);
			}

			@Override
			public Map<Resource, List<Wire>> resolveDynamic(ResolveContext context, Wiring hostWiring,
					Requirement dynamicRequirement) throws ResolutionException {
				return felix.resolveDynamic(context, hostWiring, dynamicRequirement);
			}
		};
		Request request = Request.of(catalog, platform("linux-x86_64"), kafkaAndMqttFlow());
		Resolution viaService = new OsgiCatalogResolver(service).resolve(request);
		Resolution viaFelix = resolver.resolve(request);
		assertEquals(1, calls.get());
		assertTrue(viaService.isResolved(), viaService.failure());
		assertEquals(reasons(viaFelix), reasons(viaService));
	}

	private static Map<Artifact, Reason> reasons(Resolution r) {
		return r.artifacts().stream().collect(Collectors.toMap(Resolved::artifact, Resolved::reason));
	}

	@Test
	void kafkaAndMqttFlow_againstTheWholeCatalog() throws Exception {
		Resolution r = resolve(kafkaAndMqttFlow(), "linux-x86_64");
		write(r, "kafka-and-mqtt.linux-x86_64");
		assertTrue(r.isResolved(), r.failure());
		assertEquals(Reason.FUNCTIONAL, reason(r, "camel-paho-mqtt5"));
		assertEquals(Reason.FUNCTIONAL, reason(r, "camel-log"));
		assertTrue(bsns(r).contains("org.eclipse.paho.mqttv5.client"));
		assertUnusedAbsent(r);
	}

	@Test
	void optionalDependencies_costs() throws Exception {
		Request request = Request.of(catalog, platform("linux-x86_64"), kafkaFlow());
		Resolution with = resolver.resolve(request);
		Resolution without = resolver.resolve(request.withoutOptional());
		write(without, "timer-to-kafka.linux-x86_64.without-optional");
		assertTrue(with.isResolved(), with.failure());
		assertTrue(without.isResolved(), without.failure());
		System.out.printf("timer-to-kafka: with optional %d bundles %.1f MB, without %d bundles %.1f MB%n",
				with.artifacts().size(), FeatureWriter.totalSize(with, false) / 1048576.0, without.artifacts().size(),
				FeatureWriter.totalSize(without, false) / 1048576.0);
		assertTrue(bsns(with).containsAll(bsns(without)));
	}

	@Test
	void unknownComponent_isNotResolved() {
		Flow flow = kafkaFlow();
		flow.setId("unknown");
		((To) flow.getRoutes().get(0).getSteps().get(1)).getEndpoint().setScheme("does-not-exist");
		Resolution r = resolve(flow, "linux-x86_64");
		assertFalse(r.isResolved());
		assertTrue(r.failure().contains("does-not-exist"), r.failure());
	}

	static Stream<String> adapters() throws Exception {
		Path dir = Path.of(System.getProperty("catalog.dir"));
		return Inventory.read(dir.resolve("inventory.tsv")).adapters().keySet().stream();
	}

	/**
	 * The release gate and the runtime agree: a flow that uses only the components of one adapter,
	 * resolved by this resolver against the adapter's artifacts, gives exactly the -runbundles bnd
	 * resolved for adapter.bndrun.
	 */
	@ParameterizedTest
	@MethodSource("adapters")
	void sameAsReleaseGate(String adapter) throws Exception {
		Map<String, List<Inventory.Entry>> adapters = inventory.adapters();
		Set<String> gate = adapters.get(adapter).stream().map(e -> e.coordinates().toString())
				.collect(Collectors.toCollection(TreeSet::new));
		Set<Artifact> roots = adapters.get(adapter).stream().filter(Inventory.Entry::root)
				.map(e -> artifact(e.coordinates().toString())).collect(Collectors.toSet());
		List<FunctionalRequirement> requirements = new ArrayList<>(catalog.getComponents().stream()
				.filter(t -> roots.contains(t.getArtifact()))
				.map(t -> switch (t.getKind()) {
				case LANGUAGE -> FunctionalRequirement.language(t.getName(), "adapter " + adapter);
				case DATAFORMAT -> FunctionalRequirement.dataFormat(t.getName(), "adapter " + adapter);
				default -> FunctionalRequirement.component(t.getName(), "adapter " + adapter);
				}).toList());
		// a model adapter: a flow requires the model by its namespace URI
		roots.stream().flatMap(a -> a.getCapabilities().stream())
				.filter(c -> FunctionalRequirement.MODEL.equals(c.getNamespace()))
				.flatMap(c -> c.getAttributes().stream()).filter(at -> "uri".equals(at.getName()))
				.forEach(at -> requirements.add(FunctionalRequirement.model(at.getValue(), "adapter " + adapter)));
		assertFalse(requirements.isEmpty(), "adapter " + adapter + " has neither a component twin nor a model");
		Resolution r = resolver.resolve(new Request(catalog, platform("linux-x86_64"), "adapter-" + adapter, "1.0.0", requirements)
				.restrictedTo(a -> gate.contains(coordinates(a))));
		write(r, "adapter-" + adapter);
		assertTrue(r.isResolved(), r.failure());
		Set<String> resolved = r.artifacts().stream().map(a -> coordinates(a.artifact()))
				.collect(Collectors.toCollection(TreeSet::new));
		assertEquals(gate, resolved, "resolver and release gate differ for adapter " + adapter);
	}

	private static Artifact artifact(String coordinates) {
		return catalog.getArtifacts().stream().filter(a -> coordinates(a).equals(coordinates)).findFirst().orElseThrow();
	}

	private static String coordinates(Artifact a) {
		return a.getGroupId() + ":" + a.getArtifactId() + ":" + a.getVersion()
				+ (a.getClassifier() == null ? "" : ":" + a.getClassifier());
	}
}
