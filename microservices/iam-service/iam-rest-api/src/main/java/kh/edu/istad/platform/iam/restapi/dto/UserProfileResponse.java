package kh.edu.istad.platform.iam.restapi.dto;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
        UUID uuid,
        String username,
        String email,
        boolean emailVerified,
        String givenName,
        String familyName,
        String name,
        String nickname,
        String phoneNumber,
        String pictureUrl,
        String locale,
        boolean enabled,
        boolean hasPassword,
        Instant createdAt,
        Instant passwordChangedAt
) {}