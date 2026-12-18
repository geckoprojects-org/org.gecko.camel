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
package org.eclipse.fennec.camel.demo;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import org.apache.camel.Component;
import org.apache.camel.Consumer;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.Producer;
import org.apache.camel.support.DefaultEndpoint;
import org.apache.camel.support.DefaultProducer;
import org.eclipse.fennec.demo.addressbook.AddressBookFactory;
import org.eclipse.fennec.demo.addressbook.Contact;
import org.eclipse.fennec.demo.addressbook.ContactType;
import org.eclipse.fennec.demo.addressbook.Person;

/**
 * Producer: sets the body to a random addressbook person with an e-mail address and a mobile number.
 * {@code invalidPercent} of them get a broken e-mail address (no domain), so that constraint checks
 * in a flow have something to find.
 */
public class PersonEndpoint extends DefaultEndpoint {

	static final List<String> FIRST_NAMES = List.of("Ada", "Grace", "Alan", "Barbara", "Edsger", "Margaret", "Donald",
			"Frances", "Niklaus", "Radia", "Tim", "Hedy");
	static final List<String> LAST_NAMES = List.of("Lovelace", "Hopper", "Turing", "Liskov", "Dijkstra", "Hamilton",
			"Knuth", "Allen", "Wirth", "Perlman", "Berners-Lee", "Lamarr");

	private int invalidPercent;

	PersonEndpoint(String uri, Component component) {
		super(uri, component);
	}

	/** Share (0-100) of persons with a broken e-mail address; default 0. */
	public void setInvalidPercent(int invalidPercent) {
		if (invalidPercent < 0 || invalidPercent > 100) {
			throw new IllegalArgumentException("invalidPercent must be 0-100: " + invalidPercent);
		}
		this.invalidPercent = invalidPercent;
	}

	public int getInvalidPercent() {
		return invalidPercent;
	}

	Person randomPerson() {
		ThreadLocalRandom random = ThreadLocalRandom.current();
		AddressBookFactory factory = AddressBookFactory.eINSTANCE;
		Person person = factory.createPerson();
		person.setFirstName(FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size())));
		person.setLastName(LAST_NAMES.get(random.nextInt(LAST_NAMES.size())));
		LocalDate birth = LocalDate.of(1950, 1, 1).plusDays(random.nextInt(365 * 55));
		person.setBirthDate(Date.from(birth.atStartOfDay().toInstant(ZoneOffset.UTC)));
		Contact email = factory.createContact();
		email.setType(ContactType.EMAIL);
		String local = (person.getFirstName() + "." + person.getLastName()).toLowerCase(Locale.ROOT);
		boolean broken = random.nextInt(100) < invalidPercent;
		email.setValue(broken ? local : local + "@example.org");
		Contact mobile = factory.createContact();
		mobile.setType(ContactType.MOBILE);
		mobile.setValue(String.format("+49 17%d %07d", random.nextInt(10), random.nextInt(10_000_000)));
		person.getContacts().add(email);
		person.getContacts().add(mobile);
		return person;
	}

	@Override
	public Producer createProducer() {
		return new DefaultProducer(this) {
			@Override
			public void process(Exchange exchange) {
				exchange.getMessage().setBody(randomPerson());
			}
		};
	}

	@Override
	public Consumer createConsumer(Processor processor) {
		throw new UnsupportedOperationException("demo:person is a producer only (use it after a timer)");
	}
}
