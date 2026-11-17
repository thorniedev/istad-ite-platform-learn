package kh.edu.istad.platform.iam.application.usecase.role;

import kh.edu.istad.platform.iam.application.port.out.RoleRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreateRoleUseCase {

    private final RoleRepositoryPort roleRepository;

    public Role execute(String name, String description) {
        String roleName = name.trim().toUpperCase();
        if (roleRepository.findByName(roleName).isPresent()) {
            throw new IllegalArgumentException("Role already exists: " + roleName);
        }

        Instant now = Instant.now();
        Role role = Role.builder()
                .uuid(UUID.randomUUID())
                .name(roleName)
                .description(description != null ? description.trim() : "")
                .isSystem(false)
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return roleRepository.save(role);
    }
}