package kh.edu.istad.platform.media.persistence.adapter;

import kh.edu.istad.platform.media.domain.entity.MediaAsset;
import kh.edu.istad.platform.media.domain.port.output.MediaRepositoryPort;
import kh.edu.istad.platform.media.persistence.mapper.MediaPersistenceMapper;
import kh.edu.istad.platform.media.persistence.repository.MediaAssetJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MediaRepositoryAdapter  implements MediaRepositoryPort {

    private final MediaAssetJpaRepository mediaAssetJpaRepository;
    private final MediaPersistenceMapper mediaPersistenceMapper;

    @Override
    public MediaAsset save(MediaAsset mediaAsset) {
        var entity = mediaPersistenceMapper.toEntity(mediaAsset);
        var saved = mediaAssetJpaRepository.save(entity);
        return mediaPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<MediaAsset> findById(UUID mediaId) {
        return mediaAssetJpaRepository.findById(mediaId)
                .map(mediaPersistenceMapper::toDomain);
    }
}
