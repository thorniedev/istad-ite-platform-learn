package kh.edu.istad.platform.order.domain.usecase;

import kh.edu.istad.common.domain.valueobject.CustomerId;
import kh.edu.istad.platform.order.domain.dto.message.CustomerMessageDto;
import kh.edu.istad.platform.order.domain.entity.Customer;
import kh.edu.istad.platform.order.domain.port.in.message.CustomerMessageListener;
import kh.edu.istad.platform.order.domain.port.out.repository.CustomerRepository;
import kh.edu.istad.platform.order.domain.port.out.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;


@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerMessageListenerImpl implements CustomerMessageListener{

    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public Mono<Void> customerCreated(CustomerMessageDto customerMessage) {
        return saveOrUpdateCustomer(customerMessage);
//        Customer customer = Customer.builder()
//                .customerId(new CustomerId(message.customerId()))
//                .username(message.username())
//                .firstName(message.firstName())
//                .lastName(message.lastName())
//                .build();
//
//        return customerRepository.save(customer)
//                .doOnSuccess(saved -> log.info("Synced customerId={} into order-service persistence", saved.getId().getValue()))
//                .then();
    }

    @Override
    public Mono<Void> customerUpdated(CustomerMessageDto customerMessage) {
        return saveOrUpdateCustomer(customerMessage);
    }

    private Mono<Void> saveOrUpdateCustomer(CustomerMessageDto message) {
        Customer customer = Customer.builder()
                .id(new CustomerId(message.customerId()))
                .username(message.username())
                .familyName(message.familyName())
                .givenName(message.givenName())
                .build();

        return customerRepository.save(customer)
                .doOnSuccess(saved -> log.info("Persisted customerId={} in order-service DB",
                        saved.getId().value()))
                .then();
    }

}
