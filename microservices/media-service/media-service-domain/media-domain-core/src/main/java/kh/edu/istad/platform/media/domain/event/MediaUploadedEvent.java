package kh.edu.istad.platform.media.domain.event;

import kh.edu.istad.common.domain.event.DomainEvent;
import kh.edu.istad.platform.media.domain.entity.MediaAsset;


import java.time.Instant;

public record MediaUploadedEvent(
        MediaAsset mediaAsset,
        Instant occurredAt
) implements DomainEvent<MediaAsset> {
}
