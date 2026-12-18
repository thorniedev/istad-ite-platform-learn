package kh.edu.istad.platform.iam.restapi.controller;

import kh.edu.istad.platform.iam.application.usecase.media.UploadMediaUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
public class MediaUploadRestController {

    private final UploadMediaUseCase uploadMediaUseCase;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "avatars") String folder
    ) throws IOException {
        String url = uploadMediaUseCase.execute(
                file.getBytes(),
                file.getOriginalFilename(),
                file.getContentType(),
                folder
        );
        return Map.of("url", url);
    }

    @GetMapping("/files/{fileName}")
    public ResponseEntity<Resource> serveLocalFile(@PathVariable("fileName") String fileName) throws IOException {
        Path filePath = Paths.get("data", "uploads").resolve(fileName).normalize();
        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        byte[] data = Files.readAllBytes(filePath);
        String contentType = Files.probeContentType(filePath);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType != null ? contentType : MediaType.APPLICATION_OCTET_STREAM_VALUE)
                .body(new ByteArrayResource(data));
    }
}