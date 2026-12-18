package kh.edu.istad.platform.order.domain.port.in.message;

import kh.edu.istad.platform.order.domain.port.out.message.OrderMessagePublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

// Implicit Port as a Class
@Component
@RequiredArgsConstructor
@Slf4j
public class MessagePublishUseCase {
    private final OrderMessagePublisher messagePublisher;

    public Mono<String> publishMessage( String message){
        return Mono.just("Hello Kafka");
    }
}
