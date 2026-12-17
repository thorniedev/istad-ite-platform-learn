package kh.edu.istad.platform.notification.dto;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEventDto(
        OrderDto order,
        ZonedDateTime createdAt
) {
    public record OrderDto(
            IdValue id,
            IdValue customerId,
            IdValue businessId,
            MoneyValue price,
            IdValue trackingId,
            String orderStatus,
            List<String> failureMessages,
            Long version
    ) {}

    public record IdValue(UUID value) {}

    public record MoneyValue(BigDecimal amount) {}
}