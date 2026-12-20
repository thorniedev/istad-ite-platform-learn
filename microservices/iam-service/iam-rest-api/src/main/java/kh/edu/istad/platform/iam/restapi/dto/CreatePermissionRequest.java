package kh.edu.istad.platform.iam.restapi.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePermissionRequest(
        @NotBlank String resource,
        @NotBlank String action,
        String description
) {}