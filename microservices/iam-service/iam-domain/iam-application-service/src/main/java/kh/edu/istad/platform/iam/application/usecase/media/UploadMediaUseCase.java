package kh.edu.istad.platform.iam.application.usecase.media;

import kh.edu.istad.platform.iam.application.port.out.MediaUploadPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UploadMediaUseCase {

    private final MediaUploadPort mediaUploadPort;

    public String execute(byte[] fileBytes, String originalFileName, String contentType, String folderPrefix) {
        if (fileBytes == null || fileBytes.length == 0) {
            throw new IllegalArgumentException("Upload file cannot be empty");
        }
        String folder = (folderPrefix != null && !folderPrefix.isBlank()) ? folderPrefix : "avatars";
        return mediaUploadPort.uploadMedia(fileBytes, originalFileName, contentType, folder);
    }
}