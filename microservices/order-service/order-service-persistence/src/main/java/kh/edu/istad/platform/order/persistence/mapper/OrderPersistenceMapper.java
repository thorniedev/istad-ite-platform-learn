package kh.edu.istad.platform.order.persistence.mapper;

import kh.edu.istad.common.domain.valueobject.*;
import kh.edu.istad.platform.order.domain.entity.Order;
import kh.edu.istad.platform.order.domain.valueobject.TrackingId;
import kh.edu.istad.platform.order.persistence.entity.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface OrderPersistenceMapper {

    // Domain(Order) => Entity (OrderEntity)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "customerId", source = "customerId")
    @Mapping(target = "businessId", source = "businessId")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "orderStatus", source = "orderStatus")
    @Mapping(target = "trackingId", source = "trackingId")
    @Mapping(target = "orderAddressId", ignore = true)
    @Mapping(target = "failureMessage", ignore = true)
    OrderEntity orderToOrderEntity(Order order);

    // Entity (OrderEntity) -> Domain (Order)
    // Uses Order.builder().orderId(...) when reconstituting from DB
    @Mapping(target = "id", source = "id")
    @Mapping(target = "customerId", source = "customerId")
    @Mapping(target = "businessId", source = "businessId")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "orderStatus", source = "orderStatus")
    @Mapping(target = "trackingId", source = "trackingId")
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "deliveryAddress", ignore = true)
    @Mapping(target = "failureMessages", ignore = true)
    @Mapping(target = "version", ignore = true)
    Order orderEntityToOrder(OrderEntity orderEntity);

    // Value Object <-> Entity Converters for MapStruct
    default OrderId mapOrderId(String id) {
        return id != null ? new OrderId(UUID.fromString(id)) : null;
    }
    default String mapOrderId(OrderId orderId) {
        return orderId != null && orderId.value() != null ? orderId.value().toString() : null;
    }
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
    default TrackingId mapTrackingId(UUID trackingId) {
        return trackingId != null ? new TrackingId(trackingId) : null;
    }
    default UUID mapTrackingId(TrackingId trackingId) {
        return trackingId != null ? trackingId.value() : null;
    }
    default OrderStatus mapOrderStatus(String orderStatus) {
        return orderStatus != null ? OrderStatus.valueOf(orderStatus) : null;
    }
    default String mapOrderStatus(OrderStatus orderStatus) {
        return orderStatus != null ? orderStatus.name() : null;
    }
}
