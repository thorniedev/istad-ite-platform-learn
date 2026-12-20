package kh.edu.istad.platform.media.domain.dto;

import java.util.UUID;

public record MediaAccessResponse(
        UUID mediaId,
        String accessUrl,
        boolean temporary
) {
}