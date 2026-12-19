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
package org.eclipse.fennec.camel.messaging;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import org.gecko.messaging.api.Message;
import org.gecko.messaging.api.MessageContextBuilder;
import org.gecko.messaging.api.MessagePublisher;
import org.gecko.messaging.api.MessageSubscription;
import org.gecko.messaging.api.MessagingConstants;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Filter;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceObjects;
import org.osgi.framework.ServiceReference;
import org.osgi.util.pushstream.PushStream;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Messaging through the services of OSGi Messaging: MessagePublisher, MessageSubscription and the
 * prototype MessageContextBuilder of the instance with {@code osgi.messaging.name=<target>}.
 */
final class OsgiMessaging implements Messaging {

	private final BundleContext context;
	private final Map<String, ServiceTracker<MessagePublisher, MessagePublisher>> publishers = new ConcurrentHashMap<>();
	private final Map<String, ServiceTracker<MessageContextBuilder, ServiceObjects<MessageContextBuilder>>> builders = new ConcurrentHashMap<>();

	OsgiMessaging(BundleContext context) {
		this.context = context;
	}

	private Filter filter(Class<?> type, String target) {
		String name = target == null || target.isBlank() ? "" : "(" + MessagingConstants.MESSAGING_NAME_PROPERTY + "=" + target + ")";
		try {
			return FrameworkUtil.createFilter("(&(objectClass=" + type.getName() + ")" + name + ")");
		} catch (InvalidSyntaxException e) {
			throw new IllegalArgumentException("Not a usable messaging target: " + target, e);
		}
	}

	private static String key(String target) {
		return target == null ? "" : target;
	}

	@Override
	public void publish(String target, String channel, ByteBuffer payload, String contentType, Map<String, Object> headers)
			throws Exception {
		MessagePublisher publisher = publishers.computeIfAbsent(key(target), k -> {
			ServiceTracker<MessagePublisher, MessagePublisher> t = new ServiceTracker<>(context, filter(MessagePublisher.class, target), null);
			t.open();
			return t;
		}).getService();
		ServiceObjects<MessageContextBuilder> builderObjects = builders.computeIfAbsent(key(target), k -> {
			ServiceTracker<MessageContextBuilder, ServiceObjects<MessageContextBuilder>> t = new ServiceTracker<>(context,
					filter(MessageContextBuilder.class, target), null) {
				@Override
				public ServiceObjects<MessageContextBuilder> addingService(ServiceReference<MessageContextBuilder> reference) {
					return context.getServiceObjects(reference);
				}
			};
			t.open();
			return t;
		}).getService();
		if (publisher == null || builderObjects == null) {
			throw new IllegalStateException("No messaging instance " + (target == null ? "" : target + " ")
					+ "(osgi.messaging.name) in the runtime");
		}
		MessageContextBuilder builder = builderObjects.getService();
		try {
			builder.channel(channel).content(payload).headers(headers);
			if (contentType != null) {
				builder.contentType(contentType);
			}
			Message message = builder.buildMessage();
			publisher.publish(message, channel).getValue();
		} finally {
			builderObjects.ungetService(builder);
		}
	}

	@Override
	public AutoCloseable subscribe(String target, String channel, Consumer<Message> handler) {
		ServiceTracker<MessageSubscription, PushStream<Message>> tracker = new ServiceTracker<>(context,
				filter(MessageSubscription.class, target), null) {
			@Override
			public PushStream<Message> addingService(ServiceReference<MessageSubscription> reference) {
				MessageSubscription subscription = context.getService(reference);
				if (subscription == null) {
					return null;
				}
				PushStream<Message> stream = subscription.subscribe(channel);
				stream.forEach(handler);
				return stream;
			}

			@Override
			public void removedService(ServiceReference<MessageSubscription> reference, PushStream<Message> stream) {
				stream.close();
				context.ungetService(reference);
			}
		};
		tracker.open();
		return tracker::close;
	}

	void close() {
		publishers.values().forEach(ServiceTracker::close);
		builders.values().forEach(ServiceTracker::close);
		publishers.clear();
		builders.clear();
	}
}
