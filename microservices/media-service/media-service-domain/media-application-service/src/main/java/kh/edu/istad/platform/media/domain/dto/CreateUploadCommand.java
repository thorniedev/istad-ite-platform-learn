package kh.edu.istad.platform.media.domain.dto;

import kh.edu.istad.platform.media.domain.valueobject.BucketType;

public record CreateUploadCommand(
        String ownerId,
        String originalFileName,
        String contentType,
        long fileSize,
        BucketType targetBucket,
        String folderPrefix
) {
}
