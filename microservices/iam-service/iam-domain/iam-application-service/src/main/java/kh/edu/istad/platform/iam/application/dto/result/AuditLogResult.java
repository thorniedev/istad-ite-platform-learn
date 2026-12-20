package kh.edu.istad.platform.iam.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResult(
        UUID uuid,
        String actor,
        String action,
        String category,
        String targetUser,
        String details,
        String ipAddress,
        Instant timestamp
) {}