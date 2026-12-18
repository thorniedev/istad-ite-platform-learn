package kh.edu.istad.platform.order.domain.dto.message;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PaymentResponseDto(
        UUID paymentId,
        UUID orderId,
        UUID customerId,
        BigDecimal price,
        Instant createdAt,
        String paymentStatus, // "COMPLETED", "CANCELLED", "FAILED"
        List<String> failureMessages
) {

}
