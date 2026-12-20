package kh.edu.istad.platform.order.restapi.dto;
import java.math.BigDecimal;
import java.util.UUID;
public record OrderResponse(
        UUID orderId,
        UUID customerId,
        UUID businessId,
        BigDecimal price,
        String orderStatus,
        UUID trackingId
) {
}