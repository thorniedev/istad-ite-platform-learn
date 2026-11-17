package kh.edu.istad.platform.order.domain.port.out.message;

import kh.edu.istad.platform.order.domain.dto.message.PaymentResponseDto;
import reactor.core.publisher.Mono;

public interface PaymentResponseMessageListener {
    Mono<Void> paymentCompleted(PaymentResponseDto paymentResponseDto);
    Mono<Void> paymentCancelled(PaymentResponseDto paymentResponseDto);
}
