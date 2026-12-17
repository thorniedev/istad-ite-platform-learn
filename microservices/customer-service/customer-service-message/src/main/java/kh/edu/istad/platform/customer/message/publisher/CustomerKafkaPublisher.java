package kh.edu.istad.platform.customer.message.publisher;

import kh.edu.istad.platform.customer.domain.entity.Customer;
import kh.edu.istad.platform.customer.domain.event.CustomerCreatedEvent;
import kh.edu.istad.platform.customer.domain.port.out.message.CustomerMessagePublisher;
import kh.edu.istad.platform.customer.message.dto.CustomerCreatedMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerKafkaPublisher implements CustomerMessagePublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "customer-created-events";


    @Override
    public Mono<Void> publishCustomerCreated(CustomerCreatedEvent event) {
        Customer customer = event.customer();
        UUID customerId = customer.getId().value();
        String key = customerId.toString();

        CustomerCreatedMessage message = new CustomerCreatedMessage(
                customerId,
                customer.getUsername(),
                customer.getFamilyName(),
                customer.getGivenName(),
                customer.getEmail() != null ? customer.getEmail().value() : null,
                customer.getPhoneNumber() != null ? customer.getPhoneNumber().value() : null,
                Instant.now()
        );

        return Mono.fromFuture(() -> kafkaTemplate.send(TOPIC, key, message))
                .doOnSuccess(result->log.info("Published customer-created-events for customerId={} to partition={}",
                        key, result.getRecordMetadata().partition()))
                .doOnError(ex-> log.error("Failed to publish customer-created-events for customerId={}", key, ex))
                .then();
    }

//    @Override
//    public Mono<Void> publishCustomerCreated(CustomerCreatedEvent event) {
//        UUID customerId = event.customer().getId().getValue();
//        String key = customerId.toString();
//
//        CustomerCreatedMessage payload = new CustomerCreatedMessage(
//                customerId,
//                event.customer().getUsername(),
//                event.customer().getFirstName(),
//                event.customer().getLastName(),
//                event.createdAt().toInstant()
//        );
//
//        return Mono.fromFuture(() -> kafkaTemplate.send(TOPIC, key, payload))
//                .doOnSuccess(res -> log.info("Published CustomerCreatedMessage for customerId={} to partition={}",
//                        key, res.getRecordMetadata().partition()))
//                .doOnError(ex -> log.error("Failed to publish CustomerCreatedMessage for customerId={}", key, ex))
//                .then();
//    }

}