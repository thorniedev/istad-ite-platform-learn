package kh.edu.istad.platform.order.message.listener;

import kh.edu.istad.platform.order.domain.dto.message.PaymentResponseDto;
import kh.edu.istad.platform.order.domain.port.out.message.PaymentResponseMessageListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentResponseKafkaListener {

    private final PaymentResponseMessageListener paymentResponseMessageListener;

    @KafkaListener(
            topics = "payment-events",
            groupId = "order-service-group",
            properties = {
                    "spring.json.use.type.headers=false",
                    "spring.json.value.default.type=kh.edu.istad.platform.order.domain.dto.message.PaymentResponseDto"
            }
    )
    public void onPaymentEvent(PaymentResponseDto paymentEvent) {
        log.info("Received payment response event for orderId={}, status={}",
                paymentEvent.orderId(), paymentEvent.paymentStatus());

        if ("COMPLETED".equalsIgnoreCase(paymentEvent.paymentStatus())) {
            paymentResponseMessageListener.paymentCompleted(paymentEvent).block();
        } else if ("CANCELLED".equalsIgnoreCase(paymentEvent.paymentStatus())
                || "FAILED".equalsIgnoreCase(paymentEvent.paymentStatus())) {
            paymentResponseMessageListener.paymentCancelled(paymentEvent).block();
        }
    }
}
