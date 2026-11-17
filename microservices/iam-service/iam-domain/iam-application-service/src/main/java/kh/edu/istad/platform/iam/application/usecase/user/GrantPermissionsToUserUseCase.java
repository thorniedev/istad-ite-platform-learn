package kh.edu.istad.platform.iam.application.usecase.user;

import kh.edu.istad.platform.iam.application.port.out.PermissionRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Permission;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.domain.model.UserPermission;
import kh.edu.istad.platform.iam.domain.valueobject.PermissionEffect;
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
public class GrantPermissionsToUserUseCase {

    private final UserRepositoryPort userRepository;
    private final PermissionRepositoryPort permissionRepository;

    public void execute(UUID userUuid, List<UUID> permissionUuids, String effect) {
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userUuid));

        PermissionEffect permEffect = "DENY".equalsIgnoreCase(effect) ? PermissionEffect.DENY : PermissionEffect.GRANT;
        Instant now = Instant.now();

        Set<UserPermission> userPermissions = new HashSet<>();

        for (UUID permUuid : permissionUuids) {
            Permission permission = permissionRepository.findByUuid(permUuid)
                    .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + permUuid));
            UserPermission up = UserPermission.builder()
                    .userId(user.getId())
                    .permission(permission)
                    .effect(permEffect)
                    .assignedAt(now)
                    .assignedBy("ADMIN")
                    .build();
            userPermissions.add(up);
        }

//        Set<UserPermission> userPermissions = permissionUuids.stream().map(permUuid -> {
//            Permission permission = permissionRepository.findByUuid(permUuid)
//                    .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + permUuid));
//
//            return UserPermission.builder()
//                    .uuid(UUID.randomUUID())
//                    .userId(user.getId())
//                    .permission(permission)
//                    .effect(permEffect)
//                    .isActive(true)
//                    .assignedAt(now)
//                    .createdAt(now)
//                    .updatedAt(now)
//                    .build();
//        }).collect(Collectors.toSet());

        user.setPermissions(userPermissions);
        user.setUpdatedAt(now);
        userRepository.save(user);
    }
}