package kh.edu.istad.platform.order.domain.port.in.message;

import kh.edu.istad.platform.order.domain.dto.message.CustomerMessageDto;
import reactor.core.publisher.Mono;

public interface CustomerMessageListener {

    Mono<Void> customerCreated(CustomerMessageDto customerMessage);

    Mono<Void> customerUpdated(CustomerMessageDto customerMessage);
}
