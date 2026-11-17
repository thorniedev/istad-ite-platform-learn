package kh.edu.istad.platform.media.domain.port.output;

import kh.edu.istad.platform.media.domain.entity.MediaAsset;

import java.util.Optional;
import java.util.UUID;

public interface MediaRepositoryPort {
    MediaAsset save(MediaAsset mediaAsset);
    Optional<MediaAsset> findById(UUID mediaId);
}
