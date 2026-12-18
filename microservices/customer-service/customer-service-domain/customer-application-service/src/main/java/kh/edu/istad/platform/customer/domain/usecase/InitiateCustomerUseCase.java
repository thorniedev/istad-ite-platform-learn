package kh.edu.istad.platform.customer.domain.usecase;

import kh.edu.istad.platform.customer.domain.dto.InitiateCustomerCommand;
import kh.edu.istad.platform.customer.domain.dto.InitiateCustomerResult;
import kh.edu.istad.platform.customer.domain.entity.Customer;
import kh.edu.istad.platform.customer.domain.event.CustomerCreatedEvent;
import kh.edu.istad.platform.customer.domain.port.out.CustomerRepository;
import kh.edu.istad.platform.customer.domain.port.out.message.CustomerMessagePublisher;
import kh.edu.istad.platform.customer.domain.service.CustomerDomainService;
import kh.edu.istad.platform.customer.domain.valueobject.Email;
import kh.edu.istad.platform.customer.domain.valueobject.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class InitiateCustomerUseCase {

    private final CustomerDomainService customerDomainService;
    private final CustomerRepository customerRepository;
    private final CustomerMessagePublisher customerMessagePublisher;

    public Mono<InitiateCustomerResult> execute(InitiateCustomerCommand command) {
        log.info("initiate customer usecase: {}", command);
        //customerRepository.save(null);
        // validate by load data from persistence (output port)
        // invoke application logic (called application service)
        // customerDomainService.initiateCustomer(customer);
        // save data into database (output port)
        // customerRepository.save();
        // return new InitiateCustomerResult(UUID.randomUUID());

        Customer customer = Customer.builder()
                .username(command.username())
                .familyName(command.familyName())
                .givenName(command.givenName())
                .email(new Email(command.email()))
                .phoneNumber(new PhoneNumber(command.phoneNumber()))
                .build();

        customerDomainService.initiateCustomer(customer);

        return customerRepository.save(customer)
                .flatMap(savedCustomer -> {
                    CustomerCreatedEvent event = new CustomerCreatedEvent(savedCustomer);
                    return customerMessagePublisher.publishCustomerCreated(event)
                            .thenReturn(new InitiateCustomerResult(
                                    savedCustomer.getId().value(),
                                    savedCustomer.getUsername(),
                                    savedCustomer.getFamilyName(),
                                    savedCustomer.getGivenName(),
                                    savedCustomer.getEmail() != null ? savedCustomer.getEmail().value() : null,
                                    savedCustomer.getPhoneNumber() != null ? savedCustomer.getPhoneNumber().value() : null
                            ));
                });

    }

}
