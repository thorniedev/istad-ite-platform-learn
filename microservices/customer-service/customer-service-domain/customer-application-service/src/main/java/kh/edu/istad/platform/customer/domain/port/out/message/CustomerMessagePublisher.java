package kh.edu.istad.platform.customer.domain.port.out.message;

import kh.edu.istad.platform.customer.domain.event.CustomerCreatedEvent;
import reactor.core.publisher.Mono;

public interface CustomerMessagePublisher {
    Mono<Void> publishCustomerCreated(CustomerCreatedEvent event);
}
