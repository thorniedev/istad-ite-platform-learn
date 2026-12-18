package kh.edu.istad.platform.media.domain.usecase;

import kh.edu.istad.platform.media.domain.dto.MediaAccessResponse;
import kh.edu.istad.platform.media.domain.entity.MediaAsset;
import kh.edu.istad.platform.media.domain.exception.MediaDomainException;

import kh.edu.istad.platform.media.domain.port.output.MediaRepositoryPort;
import kh.edu.istad.platform.media.domain.port.output.MediaStoragePort;
import kh.edu.istad.platform.media.domain.valueobject.BucketType;
import kh.edu.istad.platform.media.domain.valueobject.MediaStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QueryMediaAccessUseCase {

    private static final int DOWNLOAD_EXPIRY_MINUTES = 10;

    private final MediaRepositoryPort mediaRepositoryPort;
    private final MediaStoragePort mediaStoragePort;

    @Transactional(readOnly = true)
    public MediaAccessResponse getAccessUrl(UUID mediaId, String requesterId) {
        MediaAsset asset = findAssetOrThrow(mediaId);
        if (asset.getStatus() != MediaStatus.ACTIVE) {
            throw new MediaDomainException("Media asset is not active: " + mediaId);
        }

        if (asset.getTargetBucket() == BucketType.PUBLIC_MEDIA) {
            String publicUrl = mediaStoragePort.buildPublicUrl(
                    asset.getTargetBucket().getBucketName(),
                    asset.getObjectKey()
            );
            return new MediaAccessResponse(mediaId, publicUrl, false);
        }

        if (requesterId == null || !requesterId.equals(asset.getOwnerId())) {
            throw new MediaDomainException("Access denied to private media asset: " + mediaId);
        }

        String presignedGetUrl = mediaStoragePort.generatePresignedGetUrl(
                asset.getTargetBucket().getBucketName(),
                asset.getObjectKey(),
                DOWNLOAD_EXPIRY_MINUTES
        );
        return new MediaAccessResponse(mediaId, presignedGetUrl, true);
    }

    @Transactional
    public void deleteMedia(UUID mediaId, String requesterId) {
        MediaAsset asset = findAssetOrThrow(mediaId);
        if (requesterId != null && !requesterId.equals(asset.getOwnerId())) {
            throw new MediaDomainException("Only owner can delete media asset: " + mediaId);
        }

        String bucket = asset.getStatus() == MediaStatus.PENDING
                ? BucketType.TEMP_UPLOADS.getBucketName()
                : asset.getTargetBucket().getBucketName();

        mediaStoragePort.deleteObject(bucket, asset.getObjectKey());
        asset.markDeleted();
        mediaRepositoryPort.save(asset);
    }

    private MediaAsset findAssetOrThrow(UUID mediaId) {
        return mediaRepositoryPort.findById(mediaId)
                .orElseThrow(() -> new MediaDomainException("Media asset not found: " + mediaId));
    }
}