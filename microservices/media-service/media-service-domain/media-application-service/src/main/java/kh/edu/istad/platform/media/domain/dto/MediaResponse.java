package kh.edu.istad.platform.media.domain.dto;

import kh.edu.istad.platform.media.domain.valueobject.BucketType;
import kh.edu.istad.platform.media.domain.valueobject.MediaStatus;

import java.time.Instant;
import java.util.UUID;

public record MediaResponse(
        UUID mediaId,
        String ownerId,
        String originalFileName,
        String contentType,
        long fileSize,
        BucketType bucket,
        String objectKey,
        String url,
        MediaStatus status,
        Instant createdAt
) {
}