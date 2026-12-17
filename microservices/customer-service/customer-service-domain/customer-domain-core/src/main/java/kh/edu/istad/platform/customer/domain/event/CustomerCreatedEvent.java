package kh.edu.istad.platform.customer.domain.event;

import kh.edu.istad.common.domain.event.DomainEvent;
import kh.edu.istad.platform.customer.domain.entity.Customer;

public record CustomerCreatedEvent(
        Customer customer
) implements DomainEvent<Customer> {
}
