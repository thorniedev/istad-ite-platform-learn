package kh.edu.istad.platform.order.message.listener;

import kh.edu.istad.platform.order.domain.dto.message.CustomerMessageDto;
import kh.edu.istad.platform.order.domain.port.in.message.CustomerMessageListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventKafkaListener {

    private final CustomerMessageListener customerMessageListener;

    @KafkaListener(
            topics = "customer-created-events",
            groupId = "order-service-group",
            properties = {
                    "spring.json.use.type.headers=false",
                    "spring.json.value.default.type=kh.edu.istad.platform.order.domain.dto.message.CustomerMessageDto"
            }
    )
    public void onCustomerCreated(CustomerMessageDto customerMessage) {
        log.info("Received customer-created-events for customerId={}", customerMessage.customerId());
        customerMessageListener.customerCreated(customerMessage).block();
    }
}
