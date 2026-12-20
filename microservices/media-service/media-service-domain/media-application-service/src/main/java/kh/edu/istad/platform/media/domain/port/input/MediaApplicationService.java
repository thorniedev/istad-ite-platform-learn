package kh.edu.istad.platform.media.domain.port.input;

import kh.edu.istad.platform.media.domain.dto.CreateUploadCommand;
import kh.edu.istad.platform.media.domain.dto.MediaAccessResponse;
import kh.edu.istad.platform.media.domain.dto.MediaResponse;
import kh.edu.istad.platform.media.domain.dto.PresignedUploadResponse;

import java.util.UUID;

public interface MediaApplicationService {
    PresignedUploadResponse createPresignedUpload(CreateUploadCommand command);
    MediaResponse confirmUpload(UUID mediaId);
    MediaAccessResponse getAccessUrl(UUID mediaId, String requesterId);
    void deleteMedia(UUID mediaId, String requesterId);
}
