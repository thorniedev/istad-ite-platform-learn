package kh.edu.istad.platform.order.restapi.controller;

import jakarta.validation.Valid;
import kh.edu.istad.common.domain.valueobject.OrderId;
import kh.edu.istad.platform.order.domain.entity.Order;
import kh.edu.istad.platform.order.domain.event.OrderCreatedEvent;
import kh.edu.istad.platform.order.domain.port.out.message.OrderMessagePublisher;
import kh.edu.istad.platform.order.domain.port.out.repository.OrderRepository;
import kh.edu.istad.platform.order.domain.usecase.CreateOrderUseCase;
import kh.edu.istad.platform.order.domain.usecase.QueryOrderUseCase;
import kh.edu.istad.platform.order.restapi.dto.CreateOrderRequest;
import kh.edu.istad.platform.order.restapi.dto.OrderResponse;
import kh.edu.istad.platform.order.restapi.mapper.OrderWebMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
public class OrderController{

    private final CreateOrderUseCase createOrderUseCase;
    private final QueryOrderUseCase queryOrderUseCase;
    private final OrderWebMapper orderWebMapper;

    // private final OrderRepository orderRepository;
    // private final OrderRepository orderRepository; // this not follow clean architecture, it's just for testing'
    // private final OrderMessagePublisher orderMessagePublisher;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order order = orderWebMapper.toDomain(request);

        return createOrderUseCase.createOrder(order)
                .map(orderWebMapper::toResponse);

    }

    @GetMapping("/{orderId}")
    public Mono<ResponseEntity<OrderResponse>> getOrderById(@PathVariable UUID orderId) {
       return queryOrderUseCase.findById(new OrderId(orderId))
               .map(orderWebMapper::toResponse)
               .map(ResponseEntity::ok)
               .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}
