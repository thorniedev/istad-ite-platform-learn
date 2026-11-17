package kh.edu.istad.platform.iam.application.dto.result;

import java.time.Instant;

public record UserSessionResult(
        String id,
        String principal,
        String ipAddress,
        String userAgent,
        String browser,
        String os,
        String deviceType,
        String location,
        Instant creationTime,
        Instant lastAccessedTime,
        boolean current
) {
}
