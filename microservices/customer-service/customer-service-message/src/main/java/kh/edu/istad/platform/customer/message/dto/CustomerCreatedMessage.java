package kh.edu.istad.platform.customer.message.dto;

import java.time.Instant;
import java.util.UUID;

public record CustomerCreatedMessage(
        UUID customerId,
        String username,
        String familyName,
        String givenName,
        String email,
        String phoneNumber,
        Instant createdAt
) {
}