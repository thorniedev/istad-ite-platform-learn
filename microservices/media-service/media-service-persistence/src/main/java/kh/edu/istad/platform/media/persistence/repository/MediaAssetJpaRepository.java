package kh.edu.istad.platform.media.persistence.repository;

import kh.edu.istad.platform.media.persistence.entity.MediaAssetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MediaAssetJpaRepository extends JpaRepository<MediaAssetEntity, UUID> {
}
