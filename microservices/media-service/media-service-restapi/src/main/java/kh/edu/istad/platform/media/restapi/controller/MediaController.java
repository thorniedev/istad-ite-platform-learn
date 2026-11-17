package kh.edu.istad.platform.media.restapi.controller;

import jakarta.validation.Valid;
import kh.edu.istad.platform.media.domain.dto.*;
import kh.edu.istad.platform.media.domain.usecase.ConfirmMediaUploadUseCase;
import kh.edu.istad.platform.media.domain.usecase.CreatePresignedUploadUseCase;
import kh.edu.istad.platform.media.domain.usecase.QueryMediaAccessUseCase;
import kh.edu.istad.platform.media.restapi.dto.CreateUploadRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
public class MediaController {

    private final CreatePresignedUploadUseCase createPresignedUploadUseCase;
    private final ConfirmMediaUploadUseCase confirmMediaUploadUseCase;
    private final QueryMediaAccessUseCase queryMediaAccessUseCase;

    @PostMapping("/presigned-upload")
    public ResponseEntity<PresignedUploadResponse> requestUpload(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateUploadRequest request) {
        CreateUploadCommand command = new CreateUploadCommand(
                jwt.getSubject(),
                request.originalFileName(),
                request.contentType(),
                request.fileSize(),
                request.targetBucket(),
                request.folderPrefix()
        );

        return ResponseEntity.ok(createPresignedUploadUseCase.execute(command));
    }

    @PostMapping("/{mediaId}/confirm")
    public ResponseEntity<MediaResponse> confirmUpload(@PathVariable("mediaId") UUID mediaId) {
        return ResponseEntity.ok(confirmMediaUploadUseCase.execute(mediaId));
    }

    @GetMapping("/{mediaId}/access-url")
    public ResponseEntity<MediaAccessResponse> getAccessUrl(
            @PathVariable("mediaId") UUID mediaId,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ResponseEntity.ok(queryMediaAccessUseCase.getAccessUrl(mediaId, userId));
    }

    @DeleteMapping("/{mediaId}")
    public ResponseEntity<Void> deleteMedia(
            @PathVariable("mediaId") UUID mediaId,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        queryMediaAccessUseCase.deleteMedia(mediaId, userId);
        return ResponseEntity.noContent().build();
    }
}