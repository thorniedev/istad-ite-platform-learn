package kh.edu.istad.platform.iam.application.port.out;

public interface MediaUploadPort {
    String uploadMedia(byte[] data, String originalFileName, String contentType, String folderPrefix);
}