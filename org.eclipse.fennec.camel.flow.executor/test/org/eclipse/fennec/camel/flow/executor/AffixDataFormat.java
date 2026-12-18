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
package org.eclipse.fennec.camel.flow.executor;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.apache.camel.Exchange;
import org.apache.camel.spi.DataFormat;
import org.apache.camel.support.service.ServiceSupport;

/**
 * Test data format affix: marshal puts the prefix in front of the body, unmarshal takes it away.
 * Found by name through META-INF/services/org/apache/camel/dataformat/affix.
 */
public class AffixDataFormat extends ServiceSupport implements DataFormat {

	private String prefix = "";

	public String getPrefix() {
		return prefix;
	}

	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}

	@Override
	public void marshal(Exchange exchange, Object graph, OutputStream stream) throws Exception {
		stream.write((prefix + exchange.getContext().getTypeConverter().convertTo(String.class, graph))
				.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	public Object unmarshal(Exchange exchange, InputStream stream) throws Exception {
		String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		return text.startsWith(prefix) ? text.substring(prefix.length()) : text;
	}
}
