package kh.edu.istad.platform.iam.application.usecase.role;

import kh.edu.istad.platform.iam.application.port.out.RoleRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeleteRoleUseCase {

    private final RoleRepositoryPort roleRepository;

    public void execute(UUID roleUuid) {
        Role role = roleRepository.findByUuid(roleUuid)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleUuid));

        if (role.isSystem() || "ADMIN".equalsIgnoreCase(role.getName()) || "USER".equalsIgnoreCase(role.getName())) {
            throw new IllegalArgumentException("Standard system roles cannot be deleted");
        }

        roleRepository.delete(role);
    }
}