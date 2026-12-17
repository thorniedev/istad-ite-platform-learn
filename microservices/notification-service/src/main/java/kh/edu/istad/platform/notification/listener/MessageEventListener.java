package kh.edu.istad.platform.notification.listener;

import kh.edu.istad.platform.notification.dto.OrderCreatedEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class MessageEventListener {

    @KafkaListener(
            topics = "order-created-events",
            groupId = "${spring.application.name}",
            properties = {
                    "spring.json.use.type.headers=false",
                    "spring.json.value.default.type=kh.edu.istad.platform.notification.dto.OrderCreatedEventDto"
            }
    )
    public void listen(OrderCreatedEventDto event) {
        log.info("Received order-created-events message: orderId={}, customerId={}, price={}, status={}",
                event.order().id().value(),
                event.order().customerId().value(),
                event.order().price().amount(),
                event.order().orderStatus()
        );
        // Send notification
        // channel: SMS, Email, Slack, Telegram
    }

}