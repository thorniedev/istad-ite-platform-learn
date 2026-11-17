package kh.edu.istad.platform.order.domain.usecase;

import kh.edu.istad.platform.order.domain.entity.Order;
import kh.edu.istad.platform.order.domain.event.OrderCreatedEvent;
import kh.edu.istad.platform.order.domain.port.out.message.OrderMessagePublisher;
import kh.edu.istad.platform.order.domain.port.out.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime;

@Service
@RequiredArgsConstructor
public class CreateOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderMessagePublisher orderMessagePublisher;

    public Mono<Order> createOrder(Order order) {
        OrderCreatedEvent event = new OrderCreatedEvent(order, ZonedDateTime.now());

        return orderRepository.save(order)
                .flatMap(savedOrder ->
                        orderMessagePublisher.publishOrderCreated(event)
                                .thenReturn(savedOrder)
                );
    }
}
