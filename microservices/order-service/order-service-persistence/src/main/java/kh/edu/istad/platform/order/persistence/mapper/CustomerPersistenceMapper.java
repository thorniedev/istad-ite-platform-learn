package kh.edu.istad.platform.order.persistence.mapper;

import kh.edu.istad.common.domain.valueobject.CustomerId;
import kh.edu.istad.platform.order.domain.entity.Customer;
import kh.edu.istad.platform.order.persistence.entity.CustomerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.UUID;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CustomerPersistenceMapper {

    CustomerEntity customerToCustomerEntity(Customer customer);

    @Mapping(target = "id", source = "id")
    Customer customerEntityToCustomer(CustomerEntity customerEntity);

    default UUID mapCustomerIdToUuid(CustomerId customerId) {
        return customerId != null ? customerId.value() : null;
    }

    default CustomerId mapUuidToCustomerId(UUID id) {
        return id != null ? new CustomerId(id) : null;
    }
}