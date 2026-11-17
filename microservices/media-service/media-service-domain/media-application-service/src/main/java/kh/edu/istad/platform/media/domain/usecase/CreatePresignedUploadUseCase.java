package kh.edu.istad.platform.media.domain.usecase;

import kh.edu.istad.platform.media.domain.dto.CreateUploadCommand;
import kh.edu.istad.platform.media.domain.dto.PresignedUploadResponse;
import kh.edu.istad.platform.media.domain.entity.MediaAsset;
import kh.edu.istad.platform.media.domain.exception.MediaDomainException;
import kh.edu.istad.platform.media.domain.port.output.MediaRepositoryPort;
import kh.edu.istad.platform.media.domain.port.output.MediaStoragePort;
import kh.edu.istad.platform.media.domain.valueobject.BucketType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreatePresignedUploadUseCase {

    private static final int UPLOAD_EXPIRY_MINUTES = 5;

    private final MediaRepositoryPort mediaRepositoryPort;
    private final MediaStoragePort mediaStoragePort;

    @Transactional
    public PresignedUploadResponse execute(CreateUploadCommand command) {
        if (command.targetBucket() == null || command.targetBucket() == BucketType.TEMP_UPLOADS) {
            throw new MediaDomainException("Target bucket must be PUBLIC_MEDIA or PRIVATE_DOCS");
        }

        MediaAsset asset = MediaAsset.builder()
                .ownerId(command.ownerId())
                .originalFileName(command.originalFileName())
                .contentType(command.contentType())
                .fileSize(command.fileSize())
                .targetBucket(command.targetBucket())
                .build();

        asset.validateAndInitialize(command.folderPrefix());
        MediaAsset saved = mediaRepositoryPort.save(asset);

        String uploadUrl = mediaStoragePort.generatePresignedPutUrl(
                BucketType.TEMP_UPLOADS.getBucketName(),
                saved.getObjectKey(),
                saved.getContentType(),
                UPLOAD_EXPIRY_MINUTES
        );

        return new PresignedUploadResponse(
                saved.getId().value(),
                uploadUrl,
                saved.getObjectKey(),
                UPLOAD_EXPIRY_MINUTES
        );
    }
}