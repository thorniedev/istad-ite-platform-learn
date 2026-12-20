package kh.edu.istad.platform.order.persistence.adapter;

import kh.edu.istad.common.domain.valueobject.CustomerId;
import kh.edu.istad.platform.order.domain.entity.Customer;
import kh.edu.istad.platform.order.domain.port.out.repository.CustomerRepository;
import kh.edu.istad.platform.order.persistence.entity.CustomerEntity;
import kh.edu.istad.platform.order.persistence.mapper.CustomerPersistenceMapper;
import kh.edu.istad.platform.order.persistence.repository.CustomerReactiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class CustomerRepositoryImpl implements CustomerRepository {

    private final CustomerReactiveRepository customerReactiveRepository;
    private final CustomerPersistenceMapper customerPersistenceMapper;


    @Override
    public Mono<Customer> save(Customer customer) {
        CustomerEntity entity = customerPersistenceMapper.customerToCustomerEntity(customer);

        return customerReactiveRepository.existsById(entity.getId())
                .flatMap(exists -> {
                    entity.setNewRecord(!exists); // false -> SQL UPDATE, true -> SQL INSERT
                    return customerReactiveRepository.save(entity);
                })
                .map(customerPersistenceMapper::customerEntityToCustomer);
    }

    @Override
    public Mono<Customer> findById(CustomerId customerId) {
        return customerReactiveRepository.findById(customerId.value())
                .map(customerPersistenceMapper::customerEntityToCustomer);
    }
}
