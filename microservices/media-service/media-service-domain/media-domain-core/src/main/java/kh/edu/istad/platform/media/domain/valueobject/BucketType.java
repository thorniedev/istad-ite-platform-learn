package kh.edu.istad.platform.media.domain.valueobject;

public enum BucketType {
    PUBLIC_MEDIA("public-media"),
    PRIVATE_DOCS("private-docs"),
    TEMP_UPLOADS("temp-uploads");

    private final String bucketName;

    BucketType(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getBucketName() {
        return bucketName;
    }
}
