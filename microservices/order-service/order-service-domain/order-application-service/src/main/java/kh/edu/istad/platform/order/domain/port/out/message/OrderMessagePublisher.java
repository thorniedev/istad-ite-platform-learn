package kh.edu.istad.platform.order.domain.port.out.message;

import kh.edu.istad.platform.order.domain.dto.message.PaymentResponseDto;
import kh.edu.istad.platform.order.domain.event.OrderCreatedEvent;
import reactor.core.publisher.Mono;

public interface OrderMessagePublisher {
     Mono<Void> publishOrderCreated(OrderCreatedEvent event);
}