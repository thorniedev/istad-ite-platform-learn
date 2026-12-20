package kh.edu.istad.platform.iam.application.usecase.user;

import kh.edu.istad.platform.iam.application.port.out.RoleRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Role;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssignRolesToUserUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;

    public void execute(UUID userUuid, List<UUID> roleUuids, Instant expiresAt) {
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userUuid));

        Instant now = Instant.now();
        Set<UserRole> userRoles = new HashSet<>();

        for (UUID roleUuid : roleUuids) {
            Role role = roleRepository.findByUuid(roleUuid)
                    .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleUuid));
            UserRole ur = UserRole.builder()
                    .userId(user.getId())
                    .role(role)
                    .assignedAt(now)
                    .expiresAt(expiresAt)
                    .assignedBy("ADMIN")
                    .build();
            userRoles.add(ur);
        }

        user.setRoles(userRoles);
        user.setUpdatedAt(now);
        userRepository.save(user);
    }
}