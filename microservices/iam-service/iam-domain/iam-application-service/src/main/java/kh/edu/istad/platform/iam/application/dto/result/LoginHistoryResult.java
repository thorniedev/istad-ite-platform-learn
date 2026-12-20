package kh.edu.istad.platform.iam.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record LoginHistoryResult(
        UUID uuid,
        String username,
        String ipAddress,
        String browser,
        String os,
        String location,
        boolean success,
        String failureReason,
        Instant timestamp
) {}