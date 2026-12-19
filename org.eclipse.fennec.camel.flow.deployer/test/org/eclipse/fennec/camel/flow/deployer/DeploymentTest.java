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
package org.eclipse.fennec.camel.flow.deployer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.osgi.service.feature.Feature;
import org.osgi.service.feature.ID;
import org.osgi.service.featurelauncher.decorator.FeatureDecorator;
import org.osgi.service.featurelauncher.decorator.FeatureExtensionHandler;
import org.osgi.service.featurelauncher.repository.ArtifactRepository;
import org.osgi.service.featurelauncher.runtime.FeatureRuntime;
import org.osgi.service.featurelauncher.runtime.FeatureRuntime.OperationBuilder;
import org.osgi.service.featurelauncher.runtime.FeatureRuntimeException;
import org.osgi.service.featurelauncher.runtime.InstalledFeature;
import org.osgi.service.featurelauncher.runtime.RuntimeBundleMerge;
import org.osgi.service.featurelauncher.runtime.RuntimeConfigurationMerge;

import com.grack.nanojson.JsonParser;
import com.grack.nanojson.JsonParserException;

/**
 * The deployment against a stand-in of the Feature Runtime that records the operations.
 */
class DeploymentTest {

	@TempDir
	Path dir;

	private Path feature;
	private Path variables;
	private Recorder runtime;
	private Deployment deployment;

	@BeforeEach
	void setUp() {
		feature = dir.resolve("executor.json");
		variables = dir.resolve("variables.json");
		runtime = new Recorder();
		deployment = new Deployment(runtime, feature, variables, dir.resolve("repository"));
	}

	@Test
	void nothingToDeployWithoutAFile() {
		deployment.check();
		assertEquals(List.of(), runtime.operations);
		assertNull(deployment.deployed());
	}

	@Test
	void theFirstFeatureIsInstalledFromTheCatalogRepositoryWithItsVariables() throws IOException {
		write(feature, feature("1.0.0"));
		write(variables, "{\"// what\": \"comment\", \"variables\": {\"db.name\": \"/data/cards\"}}");
		deployment.check();
		assertEquals(List.of("install g:executor:1.0.0 repositories [catalog] defaults false variables {db.name=/data/cards}"),
				runtime.operations);
		assertEquals("g:executor:1.0.0", deployment.deployed().toString());
	}

	@Test
	void unchangedFilesAreNotDeployedAgain() throws IOException {
		write(feature, feature("1.0.0"));
		deployment.check();
		deployment.check();
		assertEquals(1, runtime.operations.size());
	}

	@Test
	void aChangedFeatureUpdatesTheInstalledOne() throws IOException {
		write(feature, feature("1.0.0"));
		deployment.check();
		write(feature, feature("1.0.1"));
		deployment.check();
		assertEquals("update g:executor:1.0.0 -> g:executor:1.0.1 repositories [catalog] defaults false variables {}",
				runtime.operations.get(1));
		assertEquals("g:executor:1.0.1", deployment.deployed().toString());
	}

	@Test
	void changedVariablesUpdateTheFeature() throws IOException {
		write(feature, feature("1.0.0"));
		write(variables, "{\"db.name\": \"a\"}");
		deployment.check();
		write(variables, "{\"db.name\": \"b\"}");
		deployment.check();
		assertEquals("update g:executor:1.0.0 -> g:executor:1.0.0 repositories [catalog] defaults false variables {db.name=b}",
				runtime.operations.get(1));
	}

	@Test
	void aRemovedFileRemovesTheFeature() throws IOException {
		write(feature, feature("1.0.0"));
		deployment.check();
		Files.delete(feature);
		deployment.check();
		assertEquals("remove g:executor:1.0.0", runtime.operations.get(1));
		assertNull(deployment.deployed());
	}

	@Test
	void aFailedDeploymentWaitsForTheNextChangeAndKeepsThePreviousFeature() throws IOException {
		write(feature, feature("1.0.0"));
		deployment.check();
		runtime.fail = true;
		write(feature, feature("1.0.1"));
		deployment.check();
		deployment.check();
		assertEquals(1, runtime.operations.size(), "not repeated while the files are the same");
		assertEquals("g:executor:1.0.0", deployment.deployed().toString());
		runtime.fail = false;
		write(feature, feature("1.0.2"));
		deployment.check();
		assertEquals("update g:executor:1.0.0 -> g:executor:1.0.2 repositories [catalog] defaults false variables {}",
				runtime.operations.get(1));
	}

	@Test
	void afterARestartTheInstalledFeatureOfTheExecutorIsUpdated() throws IOException {
		runtime.installed.add(installed("g:base:1.0.0", true));
		runtime.installed.add(installed("g:other:1.0.0", false));
		runtime.installed.add(installed("g:executor:1.0.0", false));
		write(feature, feature("1.0.1"));
		deployment.check();
		assertEquals("update g:executor:1.0.0 -> g:executor:1.0.1 repositories [catalog] defaults false variables {}",
				runtime.operations.get(0));
	}

	@Test
	void aFeatureWithoutIdIsNotDeployed() throws IOException {
		write(feature, "{\"bundles\": []}");
		deployment.check();
		assertEquals(List.of(), runtime.operations);
		assertNull(deployment.deployed());
	}

	private static String feature(String version) {
		return "{\"feature-resource-version\": \"1.0\", \"id\": \"g:executor:" + version + "\", \"bundles\": []}";
	}

	private static void write(Path file, String text) throws IOException {
		Files.writeString(file, text);
	}

	private static ID id(String gav) {
		String[] p = gav.split(":");
		return (ID) Proxy.newProxyInstance(DeploymentTest.class.getClassLoader(), new Class<?>[] { ID.class },
				(proxy, method, args) -> switch (method.getName()) {
				case "getGroupId" -> p[0];
				case "getArtifactId" -> p[1];
				case "getVersion" -> p[2];
				case "toString" -> gav;
				case "hashCode" -> gav.hashCode();
				case "equals" -> args[0] != null && gav.equals(args[0].toString());
				default -> throw new UnsupportedOperationException(method.getName());
				});
	}

	private static InstalledFeature installed(String gav, boolean launched) {
		ID id = id(gav);
		Feature feature = (Feature) Proxy.newProxyInstance(DeploymentTest.class.getClassLoader(),
				new Class<?>[] { Feature.class }, (proxy, method, args) -> switch (method.getName()) {
				case "getID" -> id;
				case "toString" -> gav;
				default -> throw new UnsupportedOperationException(method.getName());
				});
		return (InstalledFeature) Proxy.newProxyInstance(DeploymentTest.class.getClassLoader(),
				new Class<?>[] { InstalledFeature.class }, (proxy, method, args) -> switch (method.getName()) {
				case "getFeature", "getOriginalFeature" -> feature;
				case "isInitialLaunch" -> launched;
				case "getInstalledBundles", "getInstalledConfigurations" -> List.of();
				case "toString" -> gav;
				default -> throw new UnsupportedOperationException(method.getName());
				});
	}

	/** Records install/update/remove; the feature it "installs" has the id of the JSON. */
	static class Recorder implements FeatureRuntime {

		final List<String> operations = new ArrayList<>();
		final List<InstalledFeature> installed = new ArrayList<>();
		boolean fail;

		@Override
		public ArtifactRepository createRepository(Path path) {
			return (ArtifactRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
					new Class<?>[] { ArtifactRepository.class }, (proxy, method, args) -> "repository " + path);
		}

		@Override
		public ArtifactRepository createRepository(URI uri, Map<String, Object> props) {
			throw new UnsupportedOperationException();
		}

		@Override
		public Map<String, ArtifactRepository> getDefaultRepositories() {
			return Map.of();
		}

		@Override
		public InstallOperationBuilder install(Feature feature) {
			throw new UnsupportedOperationException();
		}

		@Override
		public InstallOperationBuilder install(Reader jsonReader) {
			return new Install(jsonReader);
		}

		@Override
		public List<InstalledFeature> getInstalledFeatures() {
			return installed;
		}

		@Override
		public void remove(ID featureId) {
			operations.add("remove " + featureId);
		}

		@Override
		public UpdateOperationBuilder update(ID featureId, Feature feature) {
			throw new UnsupportedOperationException();
		}

		@Override
		public UpdateOperationBuilder update(ID featureId, Reader jsonReader) {
			return new Update(featureId, jsonReader);
		}

		abstract class Builder<T extends OperationBuilder<T>> implements OperationBuilder<T> {

			private final String operation;
			private final ID replaced;
			private final String id;
			private final List<String> repositories = new ArrayList<>();
			private Boolean defaults;
			private Map<String, Object> variables = Map.of();

			Builder(String operation, ID replaced, Reader json) {
				this.operation = operation;
				this.replaced = replaced;
				try (Reader r = json) {
					StringBuilder sb = new StringBuilder();
					char[] buffer = new char[1024];
					for (int n; (n = r.read(buffer)) > 0;) {
						sb.append(buffer, 0, n);
					}
					this.id = JsonParser.object().from(new StringReader(sb.toString())).getString("id");
				} catch (IOException e) {
					throw new UncheckedIOException(e);
				} catch (JsonParserException e) {
					throw new IllegalArgumentException(e);
				}
			}

			@Override
			public T addRepository(String name, ArtifactRepository repository) {
				repositories.add(name);
				return self();
			}

			@Override
			public T useDefaultRepositories(boolean include) {
				defaults = include;
				return self();
			}

			@Override
			public T withBundleMerge(RuntimeBundleMerge merge) {
				return self();
			}

			@Override
			public T withConfigurationMerge(RuntimeConfigurationMerge merge) {
				return self();
			}

			@Override
			public T withVariables(Map<String, Object> variables) {
				this.variables = variables;
				return self();
			}

			@Override
			public T withDecorator(FeatureDecorator decorator) {
				return self();
			}

			@Override
			public T withExtensionHandler(String extensionName, FeatureExtensionHandler extensionHandler) {
				return self();
			}

			@Override
			public InstalledFeature complete() throws FeatureRuntimeException {
				if (fail) {
					throw new FeatureRuntimeException("bundle not in the repository");
				}
				operations.add(operation + " " + (replaced == null ? "" : replaced + " -> ") + id + " repositories "
						+ repositories + " defaults " + defaults + " variables " + variables);
				return installed(id, false);
			}

			abstract T self();
		}

		class Install extends Builder<InstallOperationBuilder> implements InstallOperationBuilder {

			Install(Reader json) {
				super("install", null, json);
			}

			@Override
			InstallOperationBuilder self() {
				return this;
			}

			@Override
			public InstalledFeature install() {
				return complete();
			}
		}

		class Update extends Builder<UpdateOperationBuilder> implements UpdateOperationBuilder {

			Update(ID replaced, Reader json) {
				super("update", replaced, json);
			}

			@Override
			UpdateOperationBuilder self() {
				return this;
			}

			@Override
			public InstalledFeature update() {
				return complete();
			}
		}
	}
}
