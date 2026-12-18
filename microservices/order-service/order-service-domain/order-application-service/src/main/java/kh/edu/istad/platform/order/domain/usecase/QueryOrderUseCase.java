package kh.edu.istad.platform.order.domain.usecase;

import kh.edu.istad.common.domain.valueobject.OrderId;
import kh.edu.istad.platform.order.domain.entity.Order;
import kh.edu.istad.platform.order.domain.port.out.repository.OrderRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class QueryOrderUseCase {

    private final OrderRepository orderRepository;
    public QueryOrderUseCase(OrderRepository orderRepository, OrderRepository orderRepository1) {
        this.orderRepository = orderRepository1;
    }

    public Mono<Order> findById(OrderId orderId) {
        return orderRepository.findById(orderId);
    }

}


