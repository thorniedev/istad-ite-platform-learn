package kh.edu.istad.platform.media.restapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import kh.edu.istad.platform.media.domain.valueobject.BucketType;

public record CreateUploadRequest(
        @NotBlank String originalFileName,
        @NotBlank String contentType,
        @NotNull @Positive Long fileSize,
        @NotNull BucketType targetBucket,
        String folderPrefix
) {}