package kh.edu.istad.platform.order.restapi.mapper;

import kh.edu.istad.common.domain.valueobject.*;
import kh.edu.istad.platform.order.domain.entity.Order;
import kh.edu.istad.platform.order.domain.valueobject.TrackingId;
import kh.edu.istad.platform.order.restapi.dto.CreateOrderRequest;
import kh.edu.istad.platform.order.restapi.dto.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.math.BigDecimal;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderWebMapper {

    @Mapping(target = "id", expression = "java(new kh.edu.istad.common.domain.valueobject.OrderId(java.util.UUID.randomUUID()))")
    @Mapping(target = "customerId", source = "customerId")
    @Mapping(target = "businessId", source = "businessId")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "orderStatus", expression = "java(kh.edu.istad.common.domain.valueobject.OrderStatus.PENDING)")
    @Mapping(target = "trackingId", expression = "java(new kh.edu.istad.platform.order.domain.valueobject.TrackingId(java.util.UUID.randomUUID()))")
    @Mapping(target = "deliveryAddress", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "failureMessages", ignore = true)
    @Mapping(target = "version", ignore = true)
    Order toDomain(CreateOrderRequest request);

    @Mapping(target = "orderId", source = "id")
    @Mapping(target = "customerId", source = "customerId")
    @Mapping(target = "businessId", source = "businessId")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "orderStatus", source = "orderStatus")
    @Mapping(target = "trackingId", source = "trackingId")
    OrderResponse toResponse(Order order);

    // Value Object conversion helpers for MapStruct
    default CustomerId mapCustomerId(UUID customerId) {
        return customerId != null ? new CustomerId(customerId) : null;
    }

    default UUID mapCustomerId(CustomerId customerId) {
        return customerId != null ? customerId.value() : null;
    }

    default BusinessId mapBusinessId(UUID businessId) {
        return businessId != null ? new BusinessId(businessId) : null;
    }

    default UUID mapBusinessId(BusinessId businessId) {
        return businessId != null ? businessId.value() : null;
    }

    default Money mapMoney(BigDecimal price) {
        return price != null ? new Money(price) : null;
    }

    default BigDecimal mapMoney(Money price) {
        return price != null ? price.amount() : null;
    }

    default UUID mapOrderId(OrderId orderId) {
        return orderId != null ? orderId.value() : null;
    }

    default UUID mapTrackingId(TrackingId trackingId) {
        return trackingId != null ? trackingId.value() : null;
    }

    default String mapOrderStatus(OrderStatus orderStatus) {
        return orderStatus != null ? orderStatus.name() : null;
    }
}