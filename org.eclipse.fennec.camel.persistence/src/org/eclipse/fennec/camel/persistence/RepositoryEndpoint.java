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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

import org.apache.camel.Component;
import org.apache.camel.Consumer;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.Processor;
import org.apache.camel.Producer;
import org.apache.camel.RuntimeCamelException;
import org.apache.camel.support.DefaultEndpoint;
import org.apache.camel.support.DefaultProducer;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.fennec.persistence.query.api.QueryResult;
import org.eclipse.fennec.persistence.repository.api.Repository;

/**
 * Producer on the repository with the id of the endpoint path. The operation comes from the header
 * {@value #OPERATION} or the endpoint option {@code operation} (default save):
 * <ul>
 * <li>{@code save}: stores the body (an EObject, or a collection of them); the body stays, now with
 * the ids the repository assigned</li>
 * <li>{@code delete}: deletes the body (an EObject)</li>
 * <li>{@code get}: the body becomes the object of {@code eClass} with the id of the header
 * {@value #ID} (or of the body), null if there is none</li>
 * <li>{@code all}: the body becomes the list of all objects of {@code eClass}</li>
 * <li>{@code count}: the body becomes the number of objects of {@code eClass}</li>
 * <li>{@code find}: the body becomes the list of objects the named query {@code query} returns, with
 * the parameters of the header {@value #PARAMETERS} (a map)</li>
 * </ul>
 * {@code eClass} is the name of an EClass of the models of {@code nsURI} (comma-separated, also the
 * flow's model requirements). Each exchange uses a repository instance of its own for the time of
 * the operation (a repository is not thread-safe); without a repository of that id the exchange fails.
 */
public class RepositoryEndpoint extends DefaultEndpoint {

	public static final String OPERATION = "CamelEmfRepoOperation";
	public static final String ID = "CamelEmfRepoId";
	public static final String PARAMETERS = "CamelEmfRepoParameters";

	enum Operation {
		SAVE, DELETE, GET, ALL, COUNT, FIND;

		static Operation of(String name) {
			try {
				return valueOf(name.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException("Unknown operation " + name + ", known: save, delete, get, all, count, find");
			}
		}
	}

	private final String repositoryId;
	private final Repositories repositories;
	private String operation = "save";
	private String nsURI;
	private String eClass;
	private String query;
	private String backend;

	RepositoryEndpoint(String uri, Component component, String repositoryId, Repositories repositories) {
		super(uri, component);
		this.repositoryId = repositoryId;
		this.repositories = repositories;
	}

	/** save, delete, get, all, count or find; default save. The header CamelEmfRepoOperation overrides it. */
	public void setOperation(String operation) {
		Operation.of(operation);
		this.operation = operation;
	}

	public String getOperation() {
		return operation;
	}

	/** The namespace URIs of the models the endpoint works on, comma-separated (also the flow's requirements). */
	public void setNsURI(String nsURI) {
		this.nsURI = nsURI;
	}

	public String getNsURI() {
		return nsURI;
	}

	/** The EClass of get, all and count, by name, in the models of nsURI. */
	public void setEClass(String eClass) {
		this.eClass = eClass;
	}

	public String getEClass() {
		return eClass;
	}

	/** The named query of find (a prepared query of the repository). */
	public void setQuery(String query) {
		this.query = query;
	}

	public String getQuery() {
		return query;
	}

	/**
	 * The backend of the repository (e.g. h2): selects the runtime template of the catalog the resolver
	 * adds to the feature. Not used at runtime: the repository is whatever the runtime registered.
	 */
	public void setBackend(String backend) {
		this.backend = backend;
	}

	public String getBackend() {
		return backend;
	}

	@Override
	protected void doStart() throws Exception {
		super.doStart();
		Operation op = Operation.of(operation);
		if ((op == Operation.GET || op == Operation.ALL || op == Operation.COUNT) && eClass == null) {
			throw new IllegalArgumentException(getEndpointUri() + ": operation " + operation + " needs eClass");
		}
		if (op == Operation.FIND && query == null) {
			throw new IllegalArgumentException(getEndpointUri() + ": operation find needs query");
		}
	}

	@Override
	protected void doStop() throws Exception {
		repositories.close(repositoryId);
		super.doStop();
	}

	EClass eClass() {
		if (eClass == null) {
			throw new IllegalArgumentException(getEndpointUri() + ": no eClass");
		}
		if (nsURI == null || nsURI.isBlank()) {
			throw new IllegalArgumentException(getEndpointUri() + ": eClass " + eClass + " needs nsURI");
		}
		EPackage.Registry registry = repositories.packages();
		for (String uri : nsURI.split(",")) {
			EPackage ePackage = registry.getEPackage(uri.trim());
			EClassifier classifier = ePackage == null ? null : ePackage.getEClassifier(eClass);
			if (classifier instanceof EClass result) {
				return result;
			}
		}
		throw new IllegalArgumentException(getEndpointUri() + ": no EClass " + eClass + " in " + nsURI);
	}

	void process(Exchange exchange) throws Exception {
		Message message = exchange.getMessage();
		String header = message.getHeader(OPERATION, String.class);
		Operation op = Operation.of(header == null ? operation : header);
		Repository repository = repositories.acquire(repositoryId);
		if (repository == null) {
			throw new RuntimeCamelException("No repository " + repositoryId + " (persistence.repository.id) in the runtime");
		}
		try {
			switch (op) {
			case SAVE -> {
				Object body = message.getBody();
				if (body instanceof Collection<?> collection) {
					List<EObject> objects = new ArrayList<>();
					for (Object o : collection) {
						objects.add((EObject) o);
					}
					repository.saveAll(objects);
				} else {
					repository.save(message.getMandatoryBody(EObject.class));
				}
			}
			case DELETE -> repository.delete(message.getMandatoryBody(EObject.class));
			case GET -> {
				Object id = message.getHeader(ID);
				message.setBody(repository.getEObject(eClass(), id == null ? message.getMandatoryBody(String.class) : id));
			}
			case ALL -> {
				try (Stream<EObject> all = repository.getAllEObjects(eClass())) {
					message.setBody(all.toList());
				}
			}
			case COUNT -> message.setBody(repository.count(eClass()));
			case FIND -> {
				@SuppressWarnings("unchecked")
				Map<String, Object> parameters = message.getHeader(PARAMETERS, Map.of(), Map.class);
				QueryResult result = repository.find(query, parameters, Map.of());
				try {
					message.setBody(result.objects().toList());
				} finally {
					result.close();
				}
			}
			}
		} finally {
			repositories.release(repositoryId, repository);
		}
	}

	@Override
	public Producer createProducer() {
		return new DefaultProducer(this) {
			@Override
			public void process(Exchange exchange) throws Exception {
				RepositoryEndpoint.this.process(exchange);
			}
		};
	}

	@Override
	public Consumer createConsumer(Processor processor) {
		throw new UnsupportedOperationException("emf-repo is a producer only: " + getEndpointUri());
	}
}
