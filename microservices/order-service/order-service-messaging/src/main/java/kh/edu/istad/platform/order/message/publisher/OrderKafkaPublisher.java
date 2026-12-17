package kh.edu.istad.platform.order.message.publisher;

import kh.edu.istad.platform.order.domain.event.OrderCreatedEvent;
import kh.edu.istad.platform.order.domain.port.out.message.OrderMessagePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderKafkaPublisher implements OrderMessagePublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "order-created-events";

    @Override
    public Mono<Void> publishOrderCreated(OrderCreatedEvent event) {
        String key = event.order().getId().toString();  // Guarantees partition ordering per order
        return Mono.fromFuture(() -> kafkaTemplate.send(TOPIC, key, event))
                .doOnSuccess(result ->
                        log.info("Published OrderCreatedEvent for orderId={} to partition={}",
                        key, result.getRecordMetadata().partition() ))
                .doOnError(ex -> log.error("Failed to publish OrderCreatedEvent for orderId={}", key, ex))
                .then();
    }

}
