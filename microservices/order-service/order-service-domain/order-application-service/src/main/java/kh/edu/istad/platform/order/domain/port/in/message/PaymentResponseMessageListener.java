package kh.edu.istad.platform.order.domain.port.in.message;

import kh.edu.istad.platform.order.domain.dto.message.PaymentResponseDto;
import reactor.core.publisher.Mono;

public interface PaymentResponseMessageListener {
    Mono<Void> paymentCompleted(PaymentResponseDto paymentResponse);
    Mono<Void> paymentCancelled(PaymentResponseDto paymentResponse);
}