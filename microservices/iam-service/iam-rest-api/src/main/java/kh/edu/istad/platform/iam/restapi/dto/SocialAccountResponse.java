package kh.edu.istad.platform.iam.restapi.dto;

import java.time.Instant;
import java.util.UUID;

public record SocialAccountResponse(
        UUID uuid,
        String provider,
        String email,
        String displayName,
        String username,
        String pictureUrl,
        Instant linkedAt
) {}