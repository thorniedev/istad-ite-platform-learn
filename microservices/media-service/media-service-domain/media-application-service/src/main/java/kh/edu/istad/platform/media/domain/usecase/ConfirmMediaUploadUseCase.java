package kh.edu.istad.platform.media.domain.usecase;


import kh.edu.istad.platform.media.domain.dto.MediaResponse;
import kh.edu.istad.platform.media.domain.entity.MediaAsset;
import kh.edu.istad.platform.media.domain.exception.MediaDomainException;
import kh.edu.istad.platform.media.domain.port.output.MediaRepositoryPort;
import kh.edu.istad.platform.media.domain.port.output.MediaStoragePort;
import kh.edu.istad.platform.media.domain.valueobject.BucketType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConfirmMediaUploadUseCase {

    private final MediaRepositoryPort mediaRepositoryPort;
    private final MediaStoragePort mediaStoragePort;

    @Transactional
    public MediaResponse execute(UUID mediaId) {
        MediaAsset asset = mediaRepositoryPort.findById(mediaId)
                .orElseThrow(() -> new MediaDomainException("Media asset not found: " + mediaId));

        boolean uploaded = mediaStoragePort.objectExists(
                BucketType.TEMP_UPLOADS.getBucketName(),
                asset.getObjectKey()
        );
        if (!uploaded) {
            throw new MediaDomainException("File not found in temp-uploads for mediaId: " + mediaId);
        }

        mediaStoragePort.moveObject(
                BucketType.TEMP_UPLOADS.getBucketName(),
                asset.getTargetBucket().getBucketName(),
                asset.getObjectKey()
        );

        asset.activate();
        MediaAsset saved = mediaRepositoryPort.save(asset);

        String url = saved.getTargetBucket() == BucketType.PUBLIC_MEDIA
                ? mediaStoragePort.buildPublicUrl(saved.getTargetBucket().getBucketName(), saved.getObjectKey())
                : null;

        return new MediaResponse(
                saved.getId().value(),
                saved.getOwnerId(),
                saved.getOriginalFileName(),
                saved.getContentType(),
                saved.getFileSize(),
                saved.getTargetBucket(),
                saved.getObjectKey(),
                url,
                saved.getStatus(),
                saved.getCreatedAt()
        );
    }
}