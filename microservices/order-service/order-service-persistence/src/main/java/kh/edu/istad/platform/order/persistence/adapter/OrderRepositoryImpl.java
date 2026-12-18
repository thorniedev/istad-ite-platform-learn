package kh.edu.istad.platform.order.persistence.adapter;

import kh.edu.istad.common.domain.valueobject.OrderId;
import kh.edu.istad.platform.order.domain.entity.Order;
import kh.edu.istad.platform.order.domain.port.out.repository.OrderRepository;
import kh.edu.istad.platform.order.persistence.entity.OrderEntity;
import kh.edu.istad.platform.order.persistence.mapper.OrderPersistenceMapper;
import kh.edu.istad.platform.order.persistence.repository.OrderReactiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderReactiveRepository orderRepository;
    private final OrderPersistenceMapper orderPersistenceMapper;

    @Override
    public Mono<Order> save(Order order) {
        OrderEntity entity = orderPersistenceMapper.orderToOrderEntity(order);
        return orderRepository.existsById(entity.getId())
                .flatMap(exists -> {
                    entity.setNewRecord(!exists); // true -> INSERT, false -> UPDATE
                    return orderRepository.save(entity);
                })
                .map(orderPersistenceMapper::orderEntityToOrder);
    }

    @Override
    public Mono<Order> findById(OrderId orderId) {
        return orderRepository.findById(orderId.value())
                .map(orderPersistenceMapper::orderEntityToOrder);
    }
}