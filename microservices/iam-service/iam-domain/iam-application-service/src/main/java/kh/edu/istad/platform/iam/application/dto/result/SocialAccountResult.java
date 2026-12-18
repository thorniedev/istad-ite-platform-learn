package kh.edu.istad.platform.iam.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record SocialAccountResult(
        UUID uuid,
        String provider,
        String providerSubject,
        String email,
        String displayName,
        String username,
        String pictureUrl,
        Instant linkedAt
) {}