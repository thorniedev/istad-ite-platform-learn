package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.validation.Valid;
import kh.edu.istad.platform.iam.application.dto.result.UserAuthoritiesResult;
import kh.edu.istad.platform.iam.application.dto.result.UserResult;
import kh.edu.istad.platform.iam.application.usecase.user.*;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.restapi.dto.AssignRolesToUserRequest;
import kh.edu.istad.platform.iam.restapi.dto.GrantPermissionsToUserRequest;
import kh.edu.istad.platform.iam.restapi.dto.UserAuthoritiesResponse;
import kh.edu.istad.platform.iam.restapi.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/api/v1/users", "/api/users"})
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UserRestController {

    private final GetAllUsersUseCase getAllUsersUseCase;
    private final GetUserUseCase getUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final EnableUserUseCase enableUserUseCase;
    private final DisableUserUseCase disableUserUseCase;
    private final LockUserUseCase lockUserUseCase;
    private final UnlockUserUseCase unlockUserUseCase;
    private final GetUserAuthoritiesUseCase getUserAuthoritiesUseCase;
    private final AssignRolesToUserUseCase assignRolesToUserUseCase;
    private final GrantPermissionsToUserUseCase grantPermissionsToUserUseCase;

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return getAllUsersUseCase.execute().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{uuid}")
    public UserResponse getUser(@PathVariable("uuid") UUID uuid) {
        UserResult result = getUserUseCase.execute(uuid);
        return new UserResponse(
                result.uuid(),
                result.username(),
                result.email(),
                result.emailVerified(),
                result.givenName() + " " + (result.familyName() != null ? result.familyName() : ""),
                result.locale(),
                result.enabled(),
                null, // pictureUrl
                Collections.emptyList(),
                result.createdAt(),
                result.createdAt()
        );
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable("uuid") UUID uuid) {
        deleteUserUseCase.execute(uuid);
    }

    @PostMapping("/{uuid}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void enableUser(@PathVariable("uuid") UUID uuid) {
        enableUserUseCase.execute(uuid);
    }

    @PostMapping("/{uuid}/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disableUser(@PathVariable("uuid") UUID uuid) {
        disableUserUseCase.execute(uuid);
    }

    @PostMapping("/{uuid}/lock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void lockUser(@PathVariable("uuid") UUID uuid) {
        lockUserUseCase.execute(uuid);
    }

    @PostMapping("/{uuid}/unlock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlockUser(@PathVariable("uuid") UUID uuid) {
        unlockUserUseCase.execute(uuid);
    }

    @GetMapping("/{uuid}/authorities")
    public UserAuthoritiesResponse getUserAuthorities(@PathVariable("uuid") UUID uuid) {
        UserAuthoritiesResult result = getUserAuthoritiesUseCase.execute(uuid);

        var roles = result.roles().stream()
                .map(r -> new UserAuthoritiesResponse.RoleAssignmentDto(r.uuid(), r.name(), r.expiresAt()))
                .toList();

        var directPermissions = result.directPermissions().stream()
                .map(p -> new UserAuthoritiesResponse.DirectPermissionDto(p, "GRANT"))
                .toList();

        return new UserAuthoritiesResponse(roles, directPermissions, result.effectivePermissions());
    }

    @PostMapping("/{uuid}/roles")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignRoles(
            @PathVariable("uuid") UUID uuid,
            @Valid @RequestBody AssignRolesToUserRequest request
    ) {
        assignRolesToUserUseCase.execute(uuid, request.roleUuids(), request.expiresAt());
    }

    @PostMapping("/{uuid}/permissions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void grantPermissions(
            @PathVariable("uuid") UUID uuid,
            @Valid @RequestBody GrantPermissionsToUserRequest request
    ) {
        grantPermissionsToUserUseCase.execute(uuid, request.permissionUuids(), request.effect());
    }

    private UserResponse toResponse(User u) {
        var roleSummaries = u.getRoles().stream()
                .map(r -> new UserResponse.RoleSummaryDto(r.getRole().getUuid(), r.getRole().getName()))
                .toList();

        return new UserResponse(
                u.getUuid(),
                u.getUsername(),
                u.getEmail(),
                u.isEmailVerified(),
                u.getFullName(),
                u.getLocale(),
                u.isEnabled(),
                u.getPictureUrl(),
                roleSummaries,
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }
}