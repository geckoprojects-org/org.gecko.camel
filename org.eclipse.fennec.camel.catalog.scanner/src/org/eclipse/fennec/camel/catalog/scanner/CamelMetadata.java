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
package org.eclipse.fennec.camel.catalog.scanner;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.apache.camel.tooling.model.BaseModel;
import org.apache.camel.tooling.model.BaseOptionModel;
import org.apache.camel.tooling.model.ComponentModel;
import org.apache.camel.tooling.model.ComponentModel.EndpointHeaderModel;
import org.apache.camel.tooling.model.DataFormatModel;
import org.apache.camel.tooling.model.JsonMapper;
import org.apache.camel.tooling.model.LanguageModel;
import org.eclipse.fennec.camel.catalog.Artifact;
import org.eclipse.fennec.camel.catalog.Capability;
import org.eclipse.fennec.camel.catalog.CatalogFactory;
import org.eclipse.fennec.camel.catalog.ComponentKind;
import org.eclipse.fennec.camel.catalog.ComponentTwin;
import org.eclipse.fennec.camel.catalog.Header;
import org.eclipse.fennec.camel.catalog.Option;
import org.eclipse.fennec.camel.catalog.OptionKind;
import org.eclipse.fennec.camel.catalog.SupportLevel;

/**
 * Reads the Camel metadata of a jar into component twins: which components, languages and data
 * formats it declares ({@code META-INF/services/org/apache/camel/component.properties},
 * {@code language.properties}, {@code dataformat.properties}) and their descriptions (the JSON under
 * {@code META-INF/org/apache/camel/}, read with camel-tooling-model). The Maven coordinates in these
 * files are those of the Camel build, not of the artifact, and are ignored.
 */
public class CamelMetadata {

	public static final String NS_COMPONENT = "camel.component";
	public static final String NS_LANGUAGE = "camel.language";
	public static final String NS_DATAFORMAT = "camel.dataformat";

	private static final String SERVICES = "META-INF/services/org/apache/camel/";
	private static final String JSON_ROOT = "META-INF/org/apache/camel/";

	private final CatalogFactory factory = CatalogFactory.eINSTANCE;
	private final ManifestTwin manifestTwin = new ManifestTwin();

	/**
	 * The twins of all components, languages and data formats the jar declares.
	 */
	public List<ComponentTwin> read(Path jar, Artifact artifact) throws IOException {
		List<ComponentTwin> result = new ArrayList<>();
		try (ZipFile zip = new ZipFile(jar.toFile())) {
			Set<String> components = declared(zip, "component.properties", "components");
			Set<String> languages = declared(zip, "language.properties", "languages");
			Set<String> dataFormats = declared(zip, "dataformat.properties", "dataFormats");
			if (components.isEmpty() && languages.isEmpty() && dataFormats.isEmpty()) {
				return result;
			}
			Enumeration<? extends ZipEntry> entries = zip.entries();
			while (entries.hasMoreElements()) {
				ZipEntry e = entries.nextElement();
				if (!e.getName().startsWith(JSON_ROOT) || !e.getName().endsWith(".json")) {
					continue;
				}
				BaseModel<?> model;
				try (InputStream in = zip.getInputStream(e)) {
					model = JsonMapper.generateModel(new String(in.readAllBytes(), StandardCharsets.UTF_8));
				} catch (RuntimeException ex) {
					continue; // not a model JSON this reader knows
				}
				ComponentTwin twin = null;
				if (model instanceof ComponentModel cm && components.contains(cm.getScheme())) {
					twin = component(cm);
				} else if (model instanceof LanguageModel lm && languages.contains(lm.getName())) {
					twin = language(lm);
				} else if (model instanceof DataFormatModel dm && dataFormats.contains(dm.getName())) {
					twin = dataFormat(dm);
				}
				if (twin != null) {
					twin.setMetadataPath(e.getName());
					twin.setArtifact(artifact);
					result.add(twin);
				}
			}
		}
		return result;
	}

	private static Set<String> declared(ZipFile zip, String file, String key) throws IOException {
		ZipEntry e = zip.getEntry(SERVICES + file);
		if (e == null) {
			return Set.of();
		}
		Properties p = new Properties();
		try (InputStream in = zip.getInputStream(e)) {
			p.load(in);
		}
		String value = p.getProperty(key, "").trim();
		return value.isEmpty() ? Set.of() : new LinkedHashSet<>(Arrays.asList(value.split("\\s+")));
	}

	private ComponentTwin component(ComponentModel m) {
		ComponentTwin t = common(m, m.getScheme(), ComponentKind.COMPONENT, NS_COMPONENT, "scheme");
		t.setSyntax(m.getSyntax());
		t.setAlternativeSyntax(blankToNull(m.getAlternativeSyntax()));
		t.setExtendsScheme(blankToNull(m.getExtendsScheme()));
		t.setConsumerOnly(m.isConsumerOnly());
		t.setProducerOnly(m.isProducerOnly());
		t.setRemote(m.isRemote());
		t.setLenientProperties(m.isLenientProperties());
		t.setAsync(m.isAsync());
		m.getComponentOptions().forEach(o -> t.getOptions().add(option(o, OptionKind.PROPERTY)));
		m.getEndpointOptions().forEach(o -> t.getOptions().add(option(o,
				"path".equals(o.getKind()) ? OptionKind.PATH : OptionKind.PARAMETER)));
		for (EndpointHeaderModel h : m.getEndpointHeaders()) {
			Header header = factory.createHeader();
			header.setName(h.getName());
			header.setJavaType(h.getJavaType());
			header.setDescription(h.getDescription());
			header.setGroup(h.getGroup());
			header.setConstantName(h.getConstantName());
			header.setDeprecated(h.isDeprecated());
			t.getHeaders().add(header);
		}
		return t;
	}

	private ComponentTwin language(LanguageModel m) {
		ComponentTwin t = common(m, m.getName(), ComponentKind.LANGUAGE, NS_LANGUAGE, "name");
		m.getOptions().forEach(o -> t.getOptions().add(option(o, OptionKind.ATTRIBUTE)));
		return t;
	}

	private ComponentTwin dataFormat(DataFormatModel m) {
		ComponentTwin t = common(m, m.getName(), ComponentKind.DATAFORMAT, NS_DATAFORMAT, "name");
		m.getOptions().forEach(o -> t.getOptions().add(option(o, OptionKind.ATTRIBUTE)));
		return t;
	}

	private ComponentTwin common(BaseModel<?> m, String name, ComponentKind kind, String namespace,
			String attribute) {
		ComponentTwin t = factory.createComponentTwin();
		t.setName(name);
		t.setKind(kind);
		t.setTitle(m.getTitle());
		t.setDescription(m.getDescription());
		t.setJavaType(m.getJavaType());
		t.setFirstVersion(m.getFirstVersion());
		t.setDeprecated(m.isDeprecated());
		if (m.getLabel() != null) {
			Arrays.stream(m.getLabel().split(",")).map(String::trim).filter(s -> !s.isEmpty())
					.forEach(t.getLabels()::add);
		}
		if (m.getSupportLevel() != null) {
			t.setSupportLevel(SupportLevel.get(m.getSupportLevel().name()));
		}
		t.setCapability(functionalCapability(namespace, attribute, name));
		return t;
	}

	/**
	 * The functional capability of a twin, e.g. {@code camel.component;scheme=kafka}. It exists only
	 * in the model, for the external resolver; no manifest declares it.
	 */
	public Capability functionalCapability(String namespace, String attribute, String name) {
		Capability c = factory.createCapability();
		c.setNamespace(namespace);
		c.getAttributes().add(manifestTwin.attribute(attribute, name));
		return c;
	}

	private Option option(BaseOptionModel o, OptionKind kind) {
		Option opt = factory.createOption();
		opt.setName(o.getName());
		opt.setKind(kind);
		opt.setDisplayName(blankToNull(o.getDisplayName()));
		opt.setDescription(o.getDescription());
		opt.setType(o.getType());
		opt.setJavaType(o.getJavaType());
		opt.setRequired(o.isRequired());
		if (o.getDefaultValue() != null) {
			opt.setDefaultValue(String.valueOf(o.getDefaultValue()));
		}
		if (o.getEnums() != null) {
			opt.getEnumValues().addAll(o.getEnums());
		}
		opt.setSecret(o.isSecret());
		opt.setGroup(o.getGroup());
		if (o.getLabel() != null) {
			Arrays.stream(o.getLabel().split(",")).map(String::trim).filter(s -> !s.isEmpty())
					.forEach(opt.getLabels()::add);
		}
		opt.setDeprecated(o.isDeprecated());
		opt.setMultiValue(o.isMultiValue());
		opt.setPrefix(blankToNull(o.getPrefix()));
		opt.setAutowired(o.isAutowired());
		return opt;
	}

	private static String blankToNull(String s) {
		return s == null || s.isBlank() ? null : s;
	}
}
