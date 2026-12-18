package kh.edu.istad.platform.order.domain.usecase;

import kh.edu.istad.common.domain.valueobject.OrderId;
import kh.edu.istad.platform.order.domain.dto.message.PaymentResponseDto;
import kh.edu.istad.platform.order.domain.exception.OrderDomainException;
import kh.edu.istad.platform.order.domain.port.out.message.OrderMessagePublisher;
import kh.edu.istad.platform.order.domain.port.out.message.PaymentResponseMessageListener;
import kh.edu.istad.platform.order.domain.port.out.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentResponseMessageListenerImpl implements PaymentResponseMessageListener {

    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public Mono<Void> paymentCompleted(PaymentResponseDto paymentResponseDto) {
        return orderRepository.findById(new OrderId(paymentResponseDto.orderId()))
                .switchIfEmpty(Mono.error(new OrderDomainException(
                        "Order not found with id: " + paymentResponseDto.orderId())))
                .flatMap(order -> {
                    order.pay(); // Domain logic: PENDING -> PAID[cite: 14]
                    return orderRepository.save(order); // Saves to PostgreSQL via persistence adapter
                })
                .doOnSuccess(saved -> log.info("Order id={} updated to PAID in database",
                        paymentResponseDto.orderId()))
                .then();
    }

    @Override
    @Transactional
    public Mono<Void> paymentCancelled(PaymentResponseDto paymentResponseDto) {
        return orderRepository.findById(new OrderId(paymentResponseDto.orderId()))
                .switchIfEmpty(Mono.error(new OrderDomainException(
                        "Order not found with id: " + paymentResponseDto.orderId())))
                .flatMap(order -> {
                    order.cancel(paymentResponseDto.failureMessages()); // Domain logic: -> CANCELLED[cite: 14]
                    return orderRepository.save(order);
                })
                .doOnSuccess(saved -> log.info("Order id={} updated to CANCELLED in database",
                        paymentResponseDto.orderId()))
                .then();
    }

}
