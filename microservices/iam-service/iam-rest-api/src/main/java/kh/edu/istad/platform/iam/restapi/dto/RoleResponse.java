package kh.edu.istad.platform.iam.restapi.dto;

import java.util.List;
import java.util.UUID;

public record RoleResponse(
        UUID uuid,
        String name,
        String description,
        boolean isSystem,
        boolean isActive,
        List<String> permissions
) {}