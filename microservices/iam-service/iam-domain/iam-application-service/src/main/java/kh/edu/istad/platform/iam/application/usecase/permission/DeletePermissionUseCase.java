package kh.edu.istad.platform.iam.application.usecase.permission;

import kh.edu.istad.platform.iam.application.port.out.PermissionRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Permission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeletePermissionUseCase {

    private final PermissionRepositoryPort permissionRepository;

    public void execute(UUID permissionUuid) {
        Permission permission = permissionRepository.findByUuid(permissionUuid)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + permissionUuid));

        // Assignment Rule: System standard permissions cannot be updated or deleted
        if (permission.isSystem()) {
            throw new IllegalArgumentException("Standard system permission cannot be modified or deleted");
        }

        permissionRepository.delete(permission);
    }
}