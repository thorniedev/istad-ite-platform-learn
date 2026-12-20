package kh.edu.istad.platform.media.domain.port.output;

public interface MediaStoragePort {
    String generatePresignedPutUrl(String bucket, String objectKey, String contentType, int expiryMinutes);
    String generatePresignedGetUrl(String bucket, String objectKey, int expiryMinutes);
    boolean objectExists(String bucket, String objectKey);
    void moveObject(String sourceBucket, String targetBucket, String objectKey);
    void deleteObject(String bucket, String objectKey);
    String buildPublicUrl(String bucket, String objectKey);
}
