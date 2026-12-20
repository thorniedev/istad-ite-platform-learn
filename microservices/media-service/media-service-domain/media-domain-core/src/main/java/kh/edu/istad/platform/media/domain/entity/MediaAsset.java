package kh.edu.istad.platform.media.domain.entity;

import kh.edu.istad.common.domain.entity.AggregateRoot;
import kh.edu.istad.common.domain.valueobject.MediaId;
import kh.edu.istad.platform.media.domain.exception.MediaDomainException;
import kh.edu.istad.platform.media.domain.valueobject.BucketType;
import kh.edu.istad.platform.media.domain.valueobject.MediaStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Getter
@Builder
public class MediaAsset extends AggregateRoot<MediaId> {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp",
            "image/svg+xml", "image/gif", "image/x-icon", "image/vnd.microsoft.icon"
    );
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB

    private final String ownerId;
    private final String originalFileName;
    private final String contentType;
    private final long fileSize;
    private BucketType targetBucket;
    private String objectKey;
    private MediaStatus status;
    private Instant createdAt;

    public void validateAndInitialize(String folderPrefix) {
        if (fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
            throw new MediaDomainException("File size must be between 1 byte and 10MB");
        }
        if (targetBucket == BucketType.PUBLIC_MEDIA && !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new MediaDomainException("Unsupported image type: " + contentType);
        }
        setId(new MediaId(UUID.randomUUID()));
        LocalDate now = LocalDate.now();
        String sanitized = originalFileName != null ? originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_") : "file.png";
        this.objectKey = String.format("%s/%d/%02d/%s-%s",
                folderPrefix != null ? folderPrefix : "avatars", now.getYear(), now.getMonthValue(), getId().value(), sanitized);
        this.status = MediaStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public void activate() {
        if (this.status != MediaStatus.PENDING) {
            throw new MediaDomainException("Only PENDING media can be activated");
        }
        this.status = MediaStatus.ACTIVE;
    }

    public void markDeleted() {
        this.status = MediaStatus.DELETED;
    }
}