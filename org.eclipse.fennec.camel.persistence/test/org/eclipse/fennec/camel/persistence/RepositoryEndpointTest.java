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
package org.eclipse.fennec.camel.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.camel.CamelContext;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.FailedToCreateRouteException;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.impl.EPackageRegistryImpl;
import org.eclipse.fennec.demo.contact.Card;
import org.eclipse.fennec.demo.contact.ContactFactory;
import org.eclipse.fennec.demo.contact.ContactPackage;
import org.eclipse.fennec.persistence.query.api.QueryResult;
import org.eclipse.fennec.persistence.repository.api.Repository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The component emf-repo in a plain Camel context against an in-memory repository stand-in.
 */
class RepositoryEndpointTest {

	static final String CT = ContactPackage.eNS_URI;

	/** Cards by id; the stand-in assigns a UUID like the JPA repository does for String ids. */
	private final Map<String, Card> store = new LinkedHashMap<>();
	private final AtomicInteger acquired = new AtomicInteger();
	private final AtomicInteger released = new AtomicInteger();
	private CamelContext context;

	private Repository repository() {
		return (Repository) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { Repository.class },
				(proxy, method, args) -> switch (method.getName()) {
				case "save" -> {
					Card card = (Card) args[0];
					if (card.getId() == null) {
						card.setId(UUID.randomUUID().toString());
					}
					store.put(card.getId(), card);
					yield null;
				}
				case "saveAll" -> {
					for (Object o : (Collection<?>) args[0]) {
						Card card = (Card) o;
						card.setId(UUID.randomUUID().toString());
						store.put(card.getId(), card);
					}
					yield null;
				}
				case "delete" -> {
					store.remove(((Card) args[0]).getId());
					yield null;
				}
				case "getEObject" -> store.get(args[1]);
				case "getAllEObjects" -> new ArrayList<EObject>(store.values()).stream();
				case "count" -> (long) store.size();
				case "find" -> {
					String prefix = (String) ((Map<?, ?>) args[1]).get("prefix");
					List<EObject> found = store.values().stream().filter(c -> c.getFamilyName().startsWith(prefix))
							.map(EObject.class::cast).toList();
					yield queryResult("byFamilyName".equals(args[0]) ? found : List.of());
				}
				default -> throw new UnsupportedOperationException(method.getName());
				});
	}

	private static QueryResult queryResult(List<EObject> objects) {
		return (QueryResult) Proxy.newProxyInstance(RepositoryEndpointTest.class.getClassLoader(),
				new Class<?>[] { QueryResult.class }, (proxy, method, args) -> switch (method.getName()) {
				case "objects" -> objects.stream();
				case "close" -> null;
				default -> throw new UnsupportedOperationException(method.getName());
				});
	}

	@BeforeEach
	void start() throws Exception {
		EPackage.Registry registry = new EPackageRegistryImpl();
		registry.put(CT, ContactPackage.eINSTANCE);
		Repository repository = repository();
		Repositories repositories = new Repositories() {
			@Override
			public Repository acquire(String repositoryId) {
				acquired.incrementAndGet();
				return "cards".equals(repositoryId) ? repository : null;
			}

			@Override
			public void release(String repositoryId, Repository r) {
				released.incrementAndGet();
			}

			@Override
			public EPackage.Registry packages() {
				return registry;
			}
		};
		context = new DefaultCamelContext();
		context.addComponent(RepositoryComponent.SCHEME, new RepositoryComponent(repositories));
		context.start();
	}

	@AfterEach
	void stop() throws Exception {
		context.close();
	}

	static Card card(String given, String family) {
		Card card = ContactFactory.eINSTANCE.createCard();
		card.setGivenName(given);
		card.setFamilyName(family);
		return card;
	}

	@Test
	void saveGetAllCountDelete() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			Card ada = assertInstanceOf(Card.class, producer.requestBody("emf-repo:cards", card("Ada", "Lovelace")));
			assertNotNull(ada.getId(), "the body carries the id the repository assigned");
			producer.requestBody("emf-repo:cards?operation=save", List.of(card("Grace", "Hopper"), card("Alan", "Turing")));
			assertEquals(3L, producer.requestBody("emf-repo:cards?operation=count&eClass=Card&nsURI=" + CT, null, Long.class));

			Object loaded = producer.requestBodyAndHeader("emf-repo:cards?operation=get&eClass=Card&nsURI=" + CT, null,
					RepositoryEndpoint.ID, ada.getId());
			assertEquals("Lovelace", ((Card) loaded).getFamilyName());
			List<?> all = producer.requestBody("emf-repo:cards?operation=all&eClass=Card&nsURI=" + CT, null, List.class);
			assertEquals(3, all.size());

			producer.requestBodyAndHeader("emf-repo:cards", ada, RepositoryEndpoint.OPERATION, "delete");
			assertNull(producer.requestBodyAndHeader("emf-repo:cards?operation=get&eClass=Card&nsURI=" + CT, ada.getId(),
					"unused", null));
			assertEquals(acquired.get(), released.get(), "every repository instance goes back");
		}
	}

	@Test
	void findWithANamedQuery() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			producer.requestBody("emf-repo:cards", List.of(card("Grace", "Hopper"), card("Alan", "Turing"), card("Ada", "Hamilton")));
			List<?> found = producer.requestBodyAndHeader("emf-repo:cards?operation=find&query=byFamilyName", null,
					RepositoryEndpoint.PARAMETERS, Map.of("prefix", "H"), List.class);
			assertEquals(2, found.size());
		}
	}

	@Test
	void unknownRepositoryFailsTheExchange() throws Exception {
		try (ProducerTemplate producer = context.createProducerTemplate()) {
			CamelExecutionException e = assertThrows(CamelExecutionException.class,
					() -> producer.requestBody("emf-repo:nowhere", card("Ada", "Lovelace")));
			assertTrue(e.getCause().getMessage().contains("No repository nowhere"), e.getCause().getMessage());
		}
	}

	@Test
	void endpointsCheckTheirOptions() {
		assertThrows(FailedToCreateRouteException.class, () -> context.addRoutes(new RouteBuilder() {
			@Override
			public void configure() {
				from("direct:count").to("emf-repo:cards?operation=count");
			}
		}));
		assertThrows(Exception.class, () -> context.getEndpoint("emf-repo:cards?operation=merge"));
		EClass card = ((RepositoryEndpoint) context.getEndpoint("emf-repo:cards?eClass=Card&nsURI=" + CT)).eClass();
		assertEquals(ContactPackage.Literals.CARD, card);
	}
}
