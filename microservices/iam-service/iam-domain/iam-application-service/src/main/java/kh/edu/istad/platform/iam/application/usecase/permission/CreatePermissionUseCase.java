package kh.edu.istad.platform.iam.application.usecase.permission;

import kh.edu.istad.platform.iam.application.port.out.PermissionRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Permission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreatePermissionUseCase {

    private final PermissionRepositoryPort permissionRepository;

    public Permission execute(String resource, String action, String description) {
        return execute(resource, action, description, "ADMIN");
    }

    public Permission execute(String resource, String action, String description, String createdBy) {
        String name = resource.trim().toLowerCase() + ":" + action.trim().toLowerCase();
        if (permissionRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Permission already exists: " + name);
        }

        String author = (createdBy != null && !createdBy.isBlank()) ? createdBy : "ADMIN";
        Instant now = Instant.now();
        Permission permission = Permission.builder()
                .uuid(UUID.randomUUID())
                .name(name)
                .resource(resource.trim().toLowerCase())
                .action(action.trim().toLowerCase())
                .description(description != null ? description.trim() : "")
                .isSystem(false)
                .isActive(true)
                .createdAt(now)
                .createdBy(author)
                .updatedAt(now)
                .updatedBy(author)
                .build();

        return permissionRepository.save(permission);
    }
}