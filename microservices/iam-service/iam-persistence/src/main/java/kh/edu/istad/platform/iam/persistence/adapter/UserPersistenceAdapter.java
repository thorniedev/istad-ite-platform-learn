package kh.edu.istad.platform.iam.persistence.adapter;

import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.domain.model.UserPermission;
import kh.edu.istad.platform.iam.domain.model.UserRole;
import kh.edu.istad.platform.iam.domain.valueobject.PermissionEffect;
import kh.edu.istad.platform.iam.persistence.entity.*;
import kh.edu.istad.platform.iam.persistence.mapper.UserPersistenceMapper;
import kh.edu.istad.platform.iam.persistence.repository.PermissionSpringDataRepository;
import kh.edu.istad.platform.iam.persistence.repository.RoleSpringDataRepository;
import kh.edu.istad.platform.iam.persistence.repository.UserSpringDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final UserSpringDataRepository userRepository;
    private final RoleSpringDataRepository roleRepository;
    private final PermissionSpringDataRepository permissionRepository;
    private final UserPersistenceMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll().stream()
                .filter(user -> !user.isDeleted())
                .map(userMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id).map(userMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUuid(UUID uuid) {
        return userRepository.findByUuid(uuid).map(userMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username).map(userMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email).map(userMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .map(userMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public User save(User user) {
        // If updating an existing user, update the managed entity directly to prevent detached cascade conflicts
        if (user.getId() != null || user.getUuid() != null) {
            Optional<UserJpaEntity> existingOpt = user.getId() != null
                    ? userRepository.findById(user.getId())
                    : userRepository.findByUuid(user.getUuid());

            if (existingOpt.isPresent()) {
                UserJpaEntity existing = existingOpt.get();

                // Core status flags (enable/disable, lock/unlock)
                existing.setEnabled(user.isEnabled());
                existing.setAccountNonLocked(user.isAccountNonLocked());
                existing.setAccountNonExpired(user.isAccountNonExpired());
                existing.setCredentialsNonExpired(user.isCredentialsNonExpired());
                existing.setTwoFactorEnabled(user.isTwoFactorEnabled());


                // Password & profile
                if (user.getPasswordHash() != null) {
                    existing.setPasswordHash(user.getPasswordHash());
                }
                existing.setGivenName(user.getGivenName());
                existing.setFamilyName(user.getFamilyName());
                existing.setMiddleName(user.getMiddleName());
                existing.setNickname(user.getNickname());
                existing.setGender(user.getGender());
                existing.setBirthdate(user.getBirthdate());
                existing.setProfileUrl(user.getProfileUrl());
                existing.setPictureUrl(user.getPictureUrl());
                existing.setWebsiteUrl(user.getWebsiteUrl());
                existing.setZoneinfo(user.getZoneinfo());
                existing.setLocale(user.getLocale() != null ? user.getLocale() : "en");
                existing.setPhoneNumber(user.getPhoneNumber());
                existing.setPhoneNumberVerified(user.isPhoneNumberVerified());
                if (user.getAddress() != null) {
                    existing.setAddress(userMapper.toEmbeddable(user.getAddress()));
                }

                existing.setFailedLoginAttempts(user.getFailedLoginAttempts());
                existing.setLastLoginAt(user.getLastLoginAt());
                existing.setPasswordChangedAt(user.getPasswordChangedAt());
                existing.setDeleted(user.isDeleted());
                existing.setEmailVerified(user.isEmailVerified());
                existing.setLockedUntil(user.getLockedUntil());
                existing.setDeletedAt(user.getDeletedAt());
                existing.setDeletedBy(user.getDeletedBy());
                existing.setUpdatedAt(Instant.now());
                existing.setUpdatedBy(user.getUpdatedBy() != null ? user.getUpdatedBy() : "SYSTEM");

                // Differential role synchronization (avoids clearing and duplicate key violations)
                if (user.getRoles() != null) {
                    Set<String> targetRoleNames = user.getRoles().stream()
                            .filter(ur -> ur.getRole() != null && ur.getRole().getName() != null)
                            .map(ur -> ur.getRole().getName())
                            .collect(Collectors.toSet());

                    existing.getRoles().removeIf(urEntity ->
                            urEntity.getRole() == null || !targetRoleNames.contains(urEntity.getRole().getName()));

                    Set<String> currentRoleNames = existing.getRoles().stream()
                            .filter(urEntity -> urEntity.getRole() != null)
                            .map(urEntity -> urEntity.getRole().getName())
                            .collect(Collectors.toSet());

                    for (UserRole ur : user.getRoles()) {
                        if (ur.getRole() != null && ur.getRole().getName() != null && !currentRoleNames.contains(ur.getRole().getName())) {
                            RoleJpaEntity roleEntity = null;
                            if (ur.getRole().getUuid() != null) {
                                roleEntity = roleRepository.findByUuid(ur.getRole().getUuid()).orElse(null);
                            } else if (ur.getRole().getId() != null) {
                                roleEntity = roleRepository.findById(ur.getRole().getId()).orElse(null);
                            } else {
                                roleEntity = roleRepository.findByName(ur.getRole().getName()).orElse(null);
                            }

                            if (roleEntity != null) {
                                UserRoleJpaEntity urEntity = UserRoleJpaEntity.builder()
                                        .user(existing)
                                        .role(roleEntity)
                                        .assignedAt(ur.getAssignedAt() != null ? ur.getAssignedAt() : Instant.now())
                                        .assignedBy(ur.getAssignedBy() != null ? ur.getAssignedBy() : "SYSTEM")
                                        .expiresAt(ur.getExpiresAt())
                                        .revokedAt(ur.getRevokedAt())
                                        .revokedBy(ur.getRevokedBy())
                                        .reason(ur.getReason())
                                        .build();
                                existing.getRoles().add(urEntity);
                            }
                        }
                    }
                }

                // Differential permission synchronization
                if (user.getPermissions() != null) {
                    Set<String> targetPermNames = user.getPermissions().stream()
                            .filter(up -> up.getPermission() != null && up.getPermission().getName() != null)
                            .map(up -> up.getPermission().getName())
                            .collect(Collectors.toSet());

                    existing.getPermissions().removeIf(upEntity ->
                            upEntity.getPermission() == null || !targetPermNames.contains(upEntity.getPermission().getName()));

                    Set<String> currentPermNames = existing.getPermissions().stream()
                            .filter(upEntity -> upEntity.getPermission() != null)
                            .map(upEntity -> upEntity.getPermission().getName())
                            .collect(Collectors.toSet());

                    for (UserPermission up : user.getPermissions()) {
                        if (up.getPermission() != null && up.getPermission().getName() != null && !currentPermNames.contains(up.getPermission().getName())) {
                            PermissionJpaEntity permEntity = null;
                            if (up.getPermission().getUuid() != null) {
                                permEntity = permissionRepository.findByUuid(up.getPermission().getUuid()).orElse(null);
                            } else if (up.getPermission().getId() != null) {
                                permEntity = permissionRepository.findById(up.getPermission().getId()).orElse(null);
                            } else {
                                permEntity = permissionRepository.findByName(up.getPermission().getName()).orElse(null);
                            }

                            if (permEntity != null) {
                                UserPermissionJpaEntity upEntity = UserPermissionJpaEntity.builder()
                                        .user(existing)
                                        .permission(permEntity)
                                        .effect(up.getEffect() != null ? up.getEffect() : PermissionEffect.GRANT)
                                        .assignedAt(up.getAssignedAt() != null ? up.getAssignedAt() : Instant.now())
                                        .assignedBy(up.getAssignedBy() != null ? up.getAssignedBy() : "SYSTEM")
                                        .expiresAt(up.getExpiresAt())
                                        .revokedAt(up.getRevokedAt())
                                        .revokedBy(up.getRevokedBy())
                                        .reason(up.getReason())
                                        .build();
                                existing.getPermissions().add(upEntity);
                            }
                        }
                    }
                }

                UserJpaEntity saved = userRepository.save(existing);
                return userMapper.toDomain(saved);
            }
        }

        // New entity insertion
        UserJpaEntity entity = userMapper.toEntity(user);
        UserJpaEntity savedEntity = userRepository.save(entity);
        return userMapper.toDomain(savedEntity);
    }
}