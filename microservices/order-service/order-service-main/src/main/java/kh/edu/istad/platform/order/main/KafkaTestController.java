package kh.edu.istad.platform.order.main;

import kh.edu.istad.common.domain.valueobject.*;
import kh.edu.istad.platform.order.domain.entity.Order;
import kh.edu.istad.platform.order.domain.event.OrderCreatedEvent;
import kh.edu.istad.platform.order.domain.port.out.message.OrderMessagePublisher;
import kh.edu.istad.platform.order.domain.port.out.repository.OrderRepository;
import kh.edu.istad.platform.order.domain.valueobject.StreetAddress;
import kh.edu.istad.platform.order.domain.valueobject.TrackingId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/test-kafka")
@RequiredArgsConstructor
public class KafkaTestController {

    private final OrderMessagePublisher orderMessagePublisher;
    private final OrderRepository orderRepository;

    // Request DTO for testing with dynamic values from Bruno
    public record PublishOrderTestRequest(
            UUID orderId,
            UUID customerId,
            UUID businessId,
            BigDecimal price
    ) {}

    /**
     * */
    @PostMapping("/publish/create")
    public Mono<ResponseEntity<Map<String, Object>>> testPublishOrder(
            @RequestBody(required = false) PublishOrderTestRequest request) {
        // Fallback to random UUID / default values if omitted in request
        UUID orderId = (request != null && request.orderId() != null)
                ? request.orderId()
                : UUID.randomUUID();
        UUID customerId = (request != null && request.customerId() != null)
                ? request.customerId()
                : UUID.randomUUID();
        UUID businessId = (request != null && request.businessId() != null)
                ? request.businessId()
                : UUID.randomUUID();
        BigDecimal price = (request != null && request.price() != null)
                ? request.price()
                : new BigDecimal("99.50");
        Order order = Order.builder()
                .id(new OrderId(orderId))
                .customerId(new CustomerId(customerId))
                .businessId(new BusinessId(businessId))
                .price(new Money(price))
                .orderStatus(OrderStatus.PENDING)
                .trackingId(new TrackingId(UUID.randomUUID()))
                .build();
        OrderCreatedEvent event = new OrderCreatedEvent(order, ZonedDateTime.now());

        // Saves order to DB and publishes OrderCreatedEvent to Kafka
        return orderRepository.save(order)
                .then(orderMessagePublisher.publishOrderCreated(event))
                .thenReturn(ResponseEntity.ok(Map.of(
                        "message", "Order created and published successfully",
                        "orderId", order.getId().value().toString(),
                        "customerId", customerId.toString(),
                        "businessId", businessId.toString(),
                        "price", price,
                        "orderStatus", order.getOrderStatus().name()
                )));

    }

    @PostMapping("/publish")
    public Mono<ResponseEntity<Map<String, Object>>> publishOrder() {
        Order dummyOrder = Order.builder()
                .id(new OrderId(UUID.randomUUID()))
                .customerId(new CustomerId(UUID.randomUUID()))
                .price(new Money(new BigDecimal("99.50")))
                .orderStatus(OrderStatus.PENDING)
                .trackingId(new TrackingId(UUID.randomUUID()))
                .businessId(new BusinessId(UUID.randomUUID()))
                .deliveryAddress(new StreetAddress(UUID.randomUUID(), "Street 271", "12000", "Phnom Penh"))
                .build();

        OrderCreatedEvent event = new OrderCreatedEvent(dummyOrder, ZonedDateTime.now());

        return orderMessagePublisher.publishOrderCreated(event)
                .then(orderMessagePublisher.publishOrderCreated(event))
                .thenReturn(ResponseEntity.ok(Map.of(
                        "message", "Order created and event published successfully",
                        "orderId", dummyOrder.getId().value().toString(),
                        "orderStatus", dummyOrder.getOrderStatus().name()
                )));
    }

    @GetMapping("/orders/{orderId}")
    public Mono<ResponseEntity<Order>> getOrderById(@PathVariable String orderId) {
        return orderRepository.findById(new OrderId(UUID.fromString(orderId)))
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}
