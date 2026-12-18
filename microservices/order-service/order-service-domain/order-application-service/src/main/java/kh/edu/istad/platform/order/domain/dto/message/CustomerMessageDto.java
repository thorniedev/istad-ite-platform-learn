package kh.edu.istad.platform.order.domain.dto.message;

import java.time.Instant;
import java.util.UUID;

public record CustomerMessageDto(
        UUID customerId,
        String username,
        String familyName,
        String givenName,
        String email,
        String phoneNumber,
        Instant createdAt
) {
}
