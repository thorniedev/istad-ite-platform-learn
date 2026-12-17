package kh.edu.istad.platform.iam.infrastructure.client;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Map;

@HttpExchange("/api/v1/media")
public interface MediaServiceClient {

    @PostExchange(value = "/presigned-upload", contentType = MediaType.APPLICATION_JSON_VALUE)
    Map<String, Object> requestPresignedUpload(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody Map<String, Object> request
    );

    @PostExchange("/{mediaId}/confirm")
    Map<String, Object> confirmUpload(
            @PathVariable("mediaId") String mediaId,
            @RequestHeader(value = "X-User-Id", required = false) String userId
    );
}