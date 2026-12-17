package kh.edu.istad.platform.iam.restapi.dto;

import java.time.Instant;

public record AdminSessionResponse(
        String id,
        String principal,
        String displayName,
        String email,
        String browser,
        String os,
        String deviceType,
        String ip,
        String location,
        Instant creationTime,
        Instant lastAccessedTime,
        boolean isCurrent
) {}