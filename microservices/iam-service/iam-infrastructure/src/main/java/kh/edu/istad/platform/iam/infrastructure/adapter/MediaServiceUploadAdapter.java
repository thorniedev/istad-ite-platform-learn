package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.port.out.MediaUploadPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class MediaServiceUploadAdapter implements MediaUploadPort {

    @Value("${media.service.url:http://localhost:8086}")
    private String mediaServiceUrl;

    @Value("${server.port:9000}")
    private String serverPort;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String uploadMedia(byte[] data, String originalFileName, String contentType, String folderPrefix) {
        // Attempt 1: Upload via microservices/media-service and MinIO
        try {
            String presignEndpoint = mediaServiceUrl + "/api/v1/media/presigned-upload";
            Map<String, Object> presignReq = Map.of(
                    "originalFileName", originalFileName != null ? originalFileName : "upload.png",
                    "contentType", contentType != null ? contentType : "image/png",
                    "fileSize", (long) data.length,
                    "targetBucket", "PUBLIC_MEDIA",
                    "folderPrefix", folderPrefix
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(presignReq, headers);

            ResponseEntity<Map> presignResp = restTemplate.postForEntity(presignEndpoint, entity, Map.class);
            if (presignResp.getStatusCode().is2xxSuccessful() && presignResp.getBody() != null) {
                String mediaId = String.valueOf(presignResp.getBody().get("mediaId"));
                String uploadUrl = String.valueOf(presignResp.getBody().get("uploadUrl"));

                // Put file bytes to MinIO uploadUrl
                HttpHeaders putHeaders = new HttpHeaders();
                putHeaders.setContentType(MediaType.parseMediaType(contentType != null ? contentType : "image/png"));
                HttpEntity<byte[]> putEntity = new HttpEntity<>(data, putHeaders);
                restTemplate.exchange(uploadUrl, HttpMethod.PUT, putEntity, Void.class);

                // Confirm upload with media-service
                String confirmEndpoint = mediaServiceUrl + "/api/v1/media/" + mediaId + "/confirm";
                ResponseEntity<Map> confirmResp = restTemplate.postForEntity(confirmEndpoint, null, Map.class);
                if (confirmResp.getStatusCode().is2xxSuccessful() && confirmResp.getBody() != null) {
                    String publicUrl = String.valueOf(confirmResp.getBody().get("url"));
                    log.info("Uploaded successfully to media-service: {}", publicUrl);
                    return publicUrl;
                }
            }
        } catch (Exception ex) {
            log.warn("media-service at {} not reachable: {}. Using resilient local storage fallback.", mediaServiceUrl, ex.getMessage());
        }

        // Attempt 2: Local storage fallback (ensures uploads always succeed without crashing)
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