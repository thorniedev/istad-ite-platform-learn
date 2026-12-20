package kh.edu.istad.platform.iam.restapi.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRoleRequest(
        @NotBlank String name,
        String description
) {}