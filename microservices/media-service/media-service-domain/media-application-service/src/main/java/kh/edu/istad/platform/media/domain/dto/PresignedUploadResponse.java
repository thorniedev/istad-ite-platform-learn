package kh.edu.istad.platform.media.domain.dto;

import java.util.UUID;

public record PresignedUploadResponse(
        UUID mediaId,
        String uploadUrl,
        String objectKey,
        int expiresInMinutes
) {
}
