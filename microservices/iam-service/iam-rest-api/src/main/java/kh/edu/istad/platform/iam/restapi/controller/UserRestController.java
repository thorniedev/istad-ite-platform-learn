package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import kh.edu.istad.platform.iam.application.dto.command.UnlinkSocialAccountCommand;
import kh.edu.istad.platform.iam.application.dto.result.SocialAccountResult;
import kh.edu.istad.platform.iam.application.dto.result.UserAuthoritiesResult;
import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.account.GetLinkedAccountsUseCase;
import kh.edu.istad.platform.iam.application.usecase.account.UnlinkSocialAccountUseCase;
import kh.edu.istad.platform.iam.application.usecase.admin.AdminResetPasswordUseCase;
import kh.edu.istad.platform.iam.application.usecase.admin.AdminTerminateSessionUseCase;
import kh.edu.istad.platform.iam.application.usecase.admin.AdminTerminateUserSessionsUseCase;
import kh.edu.istad.platform.iam.application.usecase.admin.GetUserActiveSessionsUseCase;
import kh.edu.istad.platform.iam.application.usecase.user.*;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.restapi.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('SCOPE_openid') or hasRole('ADMIN') or isAuthenticated()")
public class UserRestController {

    private final GetUserUseCase getUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final EnableUserUseCase enableUserUseCase;
    private final DisableUserUseCase disableUserUseCase;
    private final LockUserUseCase lockUserUseCase;
    private final UnlockUserUseCase unlockUserUseCase;
    private final GetUserAuthoritiesUseCase getUserAuthoritiesUseCase;
    private final AssignRolesToUserUseCase assignRolesToUserUseCase;
    private final GrantPermissionsToUserUseCase grantPermissionsToUserUseCase;
    private final GetAllUsersUseCase getAllUsersUseCase;
    private final GetLinkedAccountsUseCase getLinkedAccountsUseCase;
    private final UnlinkSocialAccountUseCase unlinkSocialAccountUseCase;
    private final AuditLogRepositoryPort auditLogPort;
    private final AdminResetPasswordUseCase adminResetPasswordUseCase;

    private final GetUserActiveSessionsUseCase getUserActiveSessionsUseCase;
    private final AdminTerminateSessionUseCase adminTerminateSessionUseCase;
    private final AdminTerminateUserSessionsUseCase adminTerminateUserSessionsUseCase;

    @GetMapping("/{uuid}/sessions")
    public List<SessionResponse> getUserSessions(@PathVariable("uuid") UUID uuid) {
        return getUserActiveSessionsUseCase.execute(uuid).stream()
                .map(s -> new SessionResponse(
                        s.id(),
                        s.browser(),
                        s.os(),
                        s.deviceType(),
                        s.ipAddress(),
                        s.location(),
                        formatLastActivity(s.lastAccessedTime()),
                        false
                ))
                .toList();
    }

    @DeleteMapping("/{uuid}/sessions/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void terminateUserSession(
            @PathVariable("uuid") UUID uuid,
            @PathVariable("sessionId") String sessionId,
            Authentication authentication,
            HttpServletRequest request
    ) {
        User user = getUserUseCase.getUser(uuid);
        String admin = authentication != null ? authentication.getName() : "admin";
        adminTerminateSessionUseCase.execute(sessionId, admin, user.getUsername(), extractIp(request));
    }

    @DeleteMapping("/{uuid}/sessions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void terminateAllUserSessionsByUuid(
            @PathVariable("uuid") UUID uuid,
            Authentication authentication,
            HttpServletRequest request
    ) {
        User user = getUserUseCase.getUser(uuid);
        String admin = authentication != null ? authentication.getName() : "admin";
        adminTerminateUserSessionsUseCase.execute(user.getUsername(), admin, extractIp(request));
    }

    // for sent email reset password
    @PostMapping("/{uuid}/reset-password")
    public AdminResetPasswordResponse resetUserPassword(
            @PathVariable("uuid") UUID uuid,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        var result = adminResetPasswordUseCase.execute(uuid);
        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "ADMIN_RESET_PASSWORD",
                "SECURITY",
                result.email(),
                "Administrator triggered password reset for user: " + result.email(),
                extractIp(httpRequest)
        );
        return new AdminResetPasswordResponse(
                result.email(),
                result.tempPassword(),
                "Password reset email sent to " + result.email()
        );
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return getAllUsersUseCase.execute().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{uuid}")
    public UserResponse getUser(@PathVariable("uuid") UUID uuid) {
        User user = getUserUseCase.getUser(uuid);
        return toResponse(user);
    }

    @GetMapping("/{uuid}/social-accounts")
    public List<SocialAccountResponse> getUserSocialAccounts(@PathVariable("uuid") UUID uuid) {
        List<SocialAccountResult> results = getLinkedAccountsUseCase.execute(uuid.toString());
        return results.stream()
                .map(s -> new SocialAccountResponse(
                        s.uuid(),
                        s.provider(),
                        s.email(),
                        s.displayName(),
                        s.username(),
                        s.pictureUrl(),
                        s.linkedAt()
                ))
                .toList();
    }

    @DeleteMapping("/{uuid}/social-accounts/{provider}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkUserSocialAccount(
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            @PathVariable String provider,
            HttpServletRequest httpRequest
    ) {
        unlinkSocialAccountUseCase.execute(new UnlinkSocialAccountCommand(uuid.toString(), provider));

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "ADMIN_UNLINK_SOCIAL_ACCOUNT",
                "ACCESS_CONTROL",
                uuid.toString(),
                "Administrator unlinked social provider " + provider.toUpperCase() + " from user " + uuid,
                extractIp(httpRequest)
        );
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            HttpServletRequest httpRequest
    ) {
        deleteUserUseCase.execute(uuid);

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "DELETE_USER",
                "USER_MANAGEMENT",
                uuid.toString(),
                "Permanently deleted user: " + uuid,
                extractIp(httpRequest)
        );
    }

    @PostMapping("/{uuid}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void enableUser(
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            HttpServletRequest httpRequest
    ) {
        enableUserUseCase.execute(uuid);

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "ENABLE_USER",
                "USER_MANAGEMENT",
                uuid.toString(),
                "Enabled user account access: " + uuid,
                extractIp(httpRequest)
        );
    }

    @PostMapping("/{uuid}/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disableUser(
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            HttpServletRequest httpRequest
    ) {
        disableUserUseCase.execute(uuid);

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "DISABLE_USER",
                "USER_MANAGEMENT",
                uuid.toString(),
                "Disabled user account access: " + uuid,
                extractIp(httpRequest)
        );
    }

    @PostMapping("/{uuid}/lock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void lockUser(
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            HttpServletRequest httpRequest
    ) {
        lockUserUseCase.execute(uuid);

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "LOCK_USER",
                "SECURITY",
                uuid.toString(),
                "Administratively locked user account: " + uuid,
                extractIp(httpRequest)
        );
    }

    @PostMapping("/{uuid}/unlock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlockUser(
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            HttpServletRequest httpRequest
    ) {
        unlockUserUseCase.execute(uuid);

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "UNLOCK_USER",
                "SECURITY",
                uuid.toString(),
                "Unlocked user account: " + uuid,
                extractIp(httpRequest)
        );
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
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            @Valid @RequestBody AssignRolesToUserRequest request,
            HttpServletRequest httpRequest
    ) {
        assignRolesToUserUseCase.execute(uuid, request.roleUuids(), request.expiresAt());

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "ASSIGN_ROLES",
                "ACCESS_CONTROL",
                uuid.toString(),
                "Updated role assignments for user: " + uuid + " -> roles count: " + request.roleUuids().size(),
                extractIp(httpRequest)
        );
    }

    @PostMapping("/{uuid}/permissions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void grantPermissions(
            Authentication authentication,
            @PathVariable("uuid") UUID uuid,
            @Valid @RequestBody GrantPermissionsToUserRequest request,
            HttpServletRequest httpRequest
    ) {
        grantPermissionsToUserUseCase.execute(uuid, request.permissionUuids(), request.effect());

        auditLogPort.record(
                authentication != null ? authentication.getName() : "admin",
                "GRANT_PERMISSION",
                "ACCESS_CONTROL",
                uuid.toString(),
                "Modified direct permissions for user: " + uuid + " (Effect: " + request.effect() + ")",
                extractIp(httpRequest)
        );
    }

    private String extractIp(HttpServletRequest request) {
        if (request == null) return "127.0.0.1";
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) return xf.split(",")[0].trim();
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }

    private String formatLastActivity(java.time.Instant time) {
        if (time == null) return "Active recently";
        java.time.Duration diff = java.time.Duration.between(time, java.time.Instant.now());
        if (diff.toMinutes() < 1) return "Active now";
        if (diff.toMinutes() < 60) return diff.toMinutes() + " mins ago";
        if (diff.toHours() < 24) return diff.toHours() + " hours ago";
        return diff.toDays() + " days ago";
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

//package kh.edu.istad.platform.iam.restapi.controller;
//
//import jakarta.validation.Valid;
//import kh.edu.istad.platform.iam.application.dto.command.UnlinkSocialAccountCommand;
//import kh.edu.istad.platform.iam.application.dto.result.SocialAccountResult;
//import kh.edu.istad.platform.iam.application.dto.result.UserAuthoritiesResult;
//import kh.edu.istad.platform.iam.application.dto.result.UserResult;
//import kh.edu.istad.platform.iam.application.usecase.account.GetLinkedAccountsUseCase;
//import kh.edu.istad.platform.iam.application.usecase.account.UnlinkSocialAccountUseCase;
//import kh.edu.istad.platform.iam.application.usecase.user.*;
//import kh.edu.istad.platform.iam.domain.model.User;
//import kh.edu.istad.platform.iam.restapi.dto.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Collections;
//import java.util.List;
//import java.util.UUID;
//
//@RestController
//@RequestMapping({"/api/v1/users", "/api/users"})
//@RequiredArgsConstructor
//@PreAuthorize("isAuthenticated()")
//public class UserRestController {
//
//    private final GetAllUsersUseCase getAllUsersUseCase;
//    private final GetUserUseCase getUserUseCase;
//    private final DeleteUserUseCase deleteUserUseCase;
//    private final EnableUserUseCase enableUserUseCase;
//    private final DisableUserUseCase disableUserUseCase;
//    private final LockUserUseCase lockUserUseCase;
//    private final UnlockUserUseCase unlockUserUseCase;
//    private final GetUserAuthoritiesUseCase getUserAuthoritiesUseCase;
//    private final AssignRolesToUserUseCase assignRolesToUserUseCase;
//    private final GrantPermissionsToUserUseCase grantPermissionsToUserUseCase;
//    private final GetLinkedAccountsUseCase getLinkedAccountsUseCase;
//    private final UnlinkSocialAccountUseCase unlinkSocialAccountUseCase;
//
//    @GetMapping
//    public List<UserResponse> getAllUsers() {
//        return getAllUsersUseCase.execute().stream()
//                .map(this::toResponse)
//                .toList();
//    }
//
//    @GetMapping("/{uuid}")
//    public UserResponse getUser(@PathVariable("uuid") UUID uuid) {
//        User user = getUserUseCase.getUser(uuid);
//        return toResponse(user);
//    }
//
//    @GetMapping("/{uuid}/social-accounts")
//    public List<SocialAccountResponse> getUserSocialAccounts(@PathVariable("uuid") UUID uuid) {
//        List<SocialAccountResult> results = getLinkedAccountsUseCase.execute(uuid.toString());
//        return results.stream()
//                .map(s -> new SocialAccountResponse(
//                        s.uuid(),
//                        s.provider(),
//                        s.email(),
//                        s.displayName(),
//                        s.username(),
//                        s.pictureUrl(),
//                        s.linkedAt()
//                ))
//                .toList();
//    }
//
//    @DeleteMapping("/{uuid}/social-accounts/{provider}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void unlinkUserSocialAccount(
//            @PathVariable("uuid") UUID uuid,
//            @PathVariable String provider
//    ) {
//        unlinkSocialAccountUseCase.execute(new UnlinkSocialAccountCommand(uuid.toString(), provider));
//    }
//
//
////    public UserResponse getUser(@PathVariable("uuid") UUID uuid) {
////        UserResult result = getUserUseCase.execute(uuid);
////        return new UserResponse(
////                result.uuid(),
////                result.username(),
////                result.email(),
////                result.emailVerified(),
////                result.givenName() + " " + (result.familyName() != null ? result.familyName() : ""),
////                result.locale(),
////                result.enabled(),
////                null, // pictureUrl
////                Collections.emptyList(),
////                result.createdAt(),
////                result.createdAt()
////        );
////    }
//
//    @DeleteMapping("/{uuid}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void deleteUser(@PathVariable("uuid") UUID uuid) {
//        deleteUserUseCase.execute(uuid);
//    }
//
//    @PostMapping("/{uuid}/enable")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void enableUser(@PathVariable("uuid") UUID uuid) {
//        enableUserUseCase.execute(uuid);
//    }
//
//    @PostMapping("/{uuid}/disable")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void disableUser(@PathVariable("uuid") UUID uuid) {
//        disableUserUseCase.execute(uuid);
//    }
//
//    @PostMapping("/{uuid}/lock")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void lockUser(@PathVariable("uuid") UUID uuid) {
//        lockUserUseCase.execute(uuid);
//    }
//
//    @PostMapping("/{uuid}/unlock")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void unlockUser(@PathVariable("uuid") UUID uuid) {
//        unlockUserUseCase.execute(uuid);
//    }
//
//    @GetMapping("/{uuid}/authorities")
//    public UserAuthoritiesResponse getUserAuthorities(@PathVariable("uuid") UUID uuid) {
//        UserAuthoritiesResult result = getUserAuthoritiesUseCase.execute(uuid);
//
//        var roles = result.roles().stream()
//                .map(r -> new UserAuthoritiesResponse.RoleAssignmentDto(r.uuid(), r.name(), r.expiresAt()))
//                .toList();
//
//        var directPermissions = result.directPermissions().stream()
//                .map(p -> new UserAuthoritiesResponse.DirectPermissionDto(p, "GRANT"))
//                .toList();
//
//        return new UserAuthoritiesResponse(roles, directPermissions, result.effectivePermissions());
//    }
//
//    @PostMapping("/{uuid}/roles")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void assignRoles(
//            @PathVariable("uuid") UUID uuid,
//            @Valid @RequestBody AssignRolesToUserRequest request
//    ) {
//        assignRolesToUserUseCase.execute(uuid, request.roleUuids(), request.expiresAt());
//    }
//
//    @PostMapping("/{uuid}/permissions")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void grantPermissions(
//            @PathVariable("uuid") UUID uuid,
//            @Valid @RequestBody GrantPermissionsToUserRequest request
//    ) {
//        grantPermissionsToUserUseCase.execute(uuid, request.permissionUuids(), request.effect());
//    }
//
//    private UserResponse toResponse(User u) {
//        var roleSummaries = u.getRoles().stream()
//                .map(r -> new UserResponse.RoleSummaryDto(r.getRole().getUuid(), r.getRole().getName()))
//                .toList();
//
//        return new UserResponse(
//                u.getUuid(),
//                u.getUsername(),
//                u.getEmail(),
//                u.isEmailVerified(),
//                u.getFullName(),
//                u.getLocale(),
//                u.isEnabled(),
//                u.getPictureUrl(),
//                roleSummaries,
//                u.getCreatedAt(),
//                u.getUpdatedAt()
//        );
//    }
//}