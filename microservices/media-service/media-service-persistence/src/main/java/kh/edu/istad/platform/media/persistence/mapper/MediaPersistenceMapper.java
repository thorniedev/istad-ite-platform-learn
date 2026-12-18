package kh.edu.istad.platform.media.persistence.mapper;

import kh.edu.istad.common.domain.valueobject.MediaId;
import kh.edu.istad.platform.media.domain.entity.MediaAsset;
import kh.edu.istad.platform.media.persistence.entity.MediaAssetEntity;
import org.springframework.stereotype.Component;

@Component
public class MediaPersistenceMapper {

    public MediaAssetEntity toEntity(MediaAsset domain) {
        return MediaAssetEntity.builder()
                .id(domain.getId().value())
                .ownerId(domain.getOwnerId())
                .originalFileName(domain.getOriginalFileName())
                .contentType(domain.getContentType())
                .fileSize(domain.getFileSize())
                .targetBucket(domain.getTargetBucket())
                .objectKey(domain.getObjectKey())
                .status(domain.getStatus())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    public MediaAsset toDomain(MediaAssetEntity entity) {
        MediaAsset asset = MediaAsset.builder()
                .ownerId(entity.getOwnerId())
                .originalFileName(entity.getOriginalFileName())
                .contentType(entity.getContentType())
                .fileSize(entity.getFileSize())
                .targetBucket(entity.getTargetBucket())
                .objectKey(entity.getObjectKey())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
        asset.setId(new MediaId(entity.getId()));
        return asset;
    }
}