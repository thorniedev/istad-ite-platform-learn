package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.port.out.MediaUploadPort;
import kh.edu.istad.platform.iam.infrastructure.client.MediaServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class MediaServiceUploadAdapter implements MediaUploadPort {

    private final MediaServiceClient mediaServiceClient;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${server.port:9000}")
    private String serverPort;

    @Override
    public String uploadMedia(byte[] data, String originalFileName, String contentType, String folderPrefix) {
        // Attempt 1: Upload via media-service and MinIO S3
        try {
            String effectiveContentType = (contentType != null && !contentType.isBlank()) ? contentType : "image/png";
            if ("image/jpg".equalsIgnoreCase(effectiveContentType)) {
                effectiveContentType = "image/jpeg";
            }
            String effectiveFileName = (originalFileName != null && !originalFileName.isBlank()) ? originalFileName : "upload.png";
            String effectiveFolder = (folderPrefix != null && !folderPrefix.isBlank()) ? folderPrefix : "avatars";

            Map<String, Object> presignReq = Map.of(
                    "originalFileName", effectiveFileName,
                    "contentType", effectiveContentType,
                    "fileSize", (long) data.length,
                    "targetBucket", "PUBLIC_MEDIA",
                    "folderPrefix", effectiveFolder
            );

            Map<String, Object> presignResp = mediaServiceClient.requestPresignedUpload("iam-service", presignReq);
            if (presignResp != null && presignResp.containsKey("uploadUrl") && presignResp.containsKey("mediaId")) {
                String mediaId = String.valueOf(presignResp.get("mediaId"));
                String uploadUrl = String.valueOf(presignResp.get("uploadUrl"));

                HttpRequest uploadRequest = HttpRequest.newBuilder()
                        .uri(URI.create(uploadUrl))
                        .header("Content-Type", effectiveContentType)
                        .PUT(HttpRequest.BodyPublishers.ofByteArray(data))
                        .build();

                HttpResponse<String> s3Response = httpClient.send(uploadRequest, HttpResponse.BodyHandlers.ofString());
                if (s3Response.statusCode() < 400) {
                    Map<String, Object> confirmResp = mediaServiceClient.confirmUpload(mediaId, "iam-service");
                    if (confirmResp != null && confirmResp.containsKey("url")) {
                        String publicUrl = String.valueOf(confirmResp.get("url"));
                        log.info("Uploaded successfully to media-service: {}", publicUrl);
                        return publicUrl;
                    }
                } else {
                    log.warn("MinIO returned HTTP {}: {}", s3Response.statusCode(), s3Response.body());
                }
            }
        } catch (Exception ex) {
            log.warn("media-service upload failed ({}). Using resilient local fallback.", ex.getMessage());
        }

        // Attempt 2: Resilient local fallback (guarantees profile and logo uploads succeed)
        return saveLocally(data, originalFileName, contentType);
    }

    private String saveLocally(byte[] data, String originalFileName, String contentType) {
        try {
            Path uploadDir = Paths.get("data", "uploads");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String ext = ".png";
            if (originalFileName != null && originalFileName.contains(".")) {
                ext = originalFileName.substring(originalFileName.lastIndexOf("."));
            } else if (contentType != null && contentType.contains("/")) {
                ext = "." + contentType.substring(contentType.indexOf("/") + 1);
            }

            String fileName = UUID.randomUUID() + ext;
            Path filePath = uploadDir.resolve(fileName);
            Files.write(filePath, data, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            return "http://localhost:" + serverPort + "/api/v1/media/files/" + fileName;
        } catch (IOException e) {
            log.error("Failed to save media locally", e);
            throw new IllegalStateException("Failed to store media file: " + e.getMessage());
        }
    }
}