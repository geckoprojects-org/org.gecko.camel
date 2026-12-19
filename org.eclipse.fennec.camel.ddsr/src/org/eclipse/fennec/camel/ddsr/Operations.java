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
package org.eclipse.fennec.camel.ddsr;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.fennec.services.Delivery;
import org.eclipse.fennec.services.Parameter;
import org.eclipse.fennec.services.ServiceImplementation;
import org.eclipse.fennec.services.ServiceInterface;
import org.eclipse.fennec.services.ServiceOperation;
import org.eclipse.fennec.services.client.DdsrException;
import org.eclipse.fennec.services.client.ServiceLocator;

/**
 * The operation of a contract in the descriptor of an implementation, and what it says about its
 * parameters and its result.
 */
final class Operations {

	private Operations() {
	}

	/**
	 * The operation of the interface in the descriptor the locator carries.
	 *
	 * @throws DdsrException if the implementation does not have it
	 */
	static ServiceOperation of(ServiceLocator locator, String interfaceName, String operationName) {
		ServiceImplementation implementation = locator.implementation();
		List<String> known = new ArrayList<>();
		if (implementation != null) {
			for (ServiceInterface si : implementation.getServiceInterfaces()) {
				if (!interfaceName.equals(si.getName())) {
					continue;
				}
				for (ServiceOperation op : si.getOperations()) {
					if (operationName.equals(op.getName())) {
						return op;
					}
					known.add(op.getName());
				}
			}
		}
		throw new DdsrException("the service " + interfaceName + " has no operation " + operationName + " " + known);
	}

	/** STREAM or BROADCAST: the result is a sequence of elements. */
	static boolean streams(ServiceOperation op) {
		Parameter returned = op.getReturnValue();
		return returned != null && (returned.getDelivery() == Delivery.STREAM || returned.getDelivery() == Delivery.BROADCAST);
	}

	/** Has a result at all. */
	static boolean returns(ServiceOperation op) {
		return op.getReturnValue() != null;
	}

	/**
	 * The Java type an argument is converted to before the call: the instance class of a data type,
	 * the primitive the type names, or null (model objects and lists go as they are).
	 */
	static Class<?> javaType(Parameter parameter) {
		if (parameter.getUpperBound() != 1 && parameter.getUpperBound() != 0) {
			return null;
		}
		EClassifier type = parameter.getEType();
		if (type instanceof EDataType dataType && dataType.getInstanceClass() != null) {
			return box(dataType.getInstanceClass());
		}
		if (type != null || parameter.getType() == null) {
			return null;
		}
		return switch (parameter.getType().toLowerCase(Locale.ROOT)) {
		case "string", "estring" -> String.class;
		case "boolean", "eboolean" -> Boolean.class;
		case "int", "integer", "eint" -> Integer.class;
		case "long", "elong" -> Long.class;
		case "short", "eshort" -> Short.class;
		case "byte", "ebyte" -> Byte.class;
		case "double", "edouble" -> Double.class;
		case "float", "efloat" -> Float.class;
		default -> null;
		};
	}

	private static Class<?> box(Class<?> type) {
		if (!type.isPrimitive()) {
			return type;
		}
		if (type == boolean.class) {
			return Boolean.class;
		}
		if (type == int.class) {
			return Integer.class;
		}
		if (type == long.class) {
			return Long.class;
		}
		if (type == double.class) {
			return Double.class;
		}
		if (type == float.class) {
			return Float.class;
		}
		if (type == short.class) {
			return Short.class;
		}
		if (type == byte.class) {
			return Byte.class;
		}
		return type == char.class ? Character.class : type;
	}
}
