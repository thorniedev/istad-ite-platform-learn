package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import kh.edu.istad.platform.iam.application.dto.command.ChangePasswordCommand;
import kh.edu.istad.platform.iam.application.dto.command.DeactivateAccountCommand;
import kh.edu.istad.platform.iam.application.dto.command.UnlinkSocialAccountCommand;
import kh.edu.istad.platform.iam.application.dto.command.UpdateUserProfileCommand;
import kh.edu.istad.platform.iam.application.dto.result.SocialAccountResult;
import kh.edu.istad.platform.iam.application.dto.result.UserProfileResult;
import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;
import kh.edu.istad.platform.iam.application.usecase.account.*;
import kh.edu.istad.platform.iam.restapi.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AccountRestController {

    private final GetUserProfileUseCase getUserProfileUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;
    private final ChangeUserPasswordUseCase changeUserPasswordUseCase;
    private final GetLinkedAccountsUseCase getLinkedAccountsUseCase;
    private final UnlinkSocialAccountUseCase unlinkSocialAccountUseCase;
    private final DeactivateAccountUseCase deactivateAccountUseCase;
    // new implement for new assigement
    private final GetActiveSessionsUseCase getActiveSessionsUseCase;
    private final TerminateAllSessionsUseCase terminateAllSessionsUseCase;
    private final TerminateSessionUseCase terminateSessionUseCase;

    @GetMapping("/profile")
    public UserProfileResponse getProfile(Authentication authentication) {
        String principalName = resolvePrincipalName(authentication);
        UserProfileResult result = getUserProfileUseCase.execute(principalName);
        return toProfileResponse(result);
    }

    @PutMapping("/profile")
    public UserProfileResponse updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateUserProfileRequest request
    ) {
        String principalName = resolvePrincipalName(authentication);
        UpdateUserProfileCommand command = new UpdateUserProfileCommand(
                principalName,
                request.givenName(),
                request.familyName(),
                request.nickname(),
                request.phoneNumber(),
                request.locale(),
                request.pictureUrl()
        );
        UserProfileResult result = updateUserProfileUseCase.execute(command);
        return toProfileResponse(result);
    }

    @PostMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        String principalName = resolvePrincipalName(authentication);
        ChangePasswordCommand command = new ChangePasswordCommand(
                principalName,
                request.currentPassword(),
                request.newPassword(),
                request.confirmPassword()
        );
        changeUserPasswordUseCase.execute(command);
    }

    @GetMapping("/social-accounts")
    public List<SocialAccountResponse> getSocialAccounts(Authentication authentication) {
        String principalName = resolvePrincipalName(authentication);
        List<SocialAccountResult> results = getLinkedAccountsUseCase.execute(principalName);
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

    @DeleteMapping("/social-accounts/{provider}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkSocialAccount(
            Authentication authentication,
            @PathVariable String provider
    ) {
        String principalName = resolvePrincipalName(authentication);
        UnlinkSocialAccountCommand command = new UnlinkSocialAccountCommand(principalName, provider);
        unlinkSocialAccountUseCase.execute(command);
    }

    @PostMapping("/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateAccount(Authentication authentication) {
        String principalName = resolvePrincipalName(authentication);
        DeactivateAccountCommand command = new DeactivateAccountCommand(principalName, "User requested deactivation");
        deactivateAccountUseCase.execute(command);
    }

    // New
    // Active Sessions endpoints
    @GetMapping("/sessions")
    public List<SessionResponse> getActiveSessions(Authentication authentication, HttpServletRequest request) {
        String principalName = resolvePrincipalName(authentication);
        HttpSession session = request.getSession(false);
        String currentSessionId = session != null ? session.getId() : "";
        List<UserSessionResult> results = getActiveSessionsUseCase.execute(principalName, currentSessionId);
        return results.stream()
                .map(s -> new SessionResponse(
                        s.id(),
                        s.browser(),
                        s.os(),
                        s.deviceType(),
                        s.ipAddress(),
                        s.location(),
                        formatLastActivity(s.lastAccessedTime(), s.current()),
                        s.current()
                ))
                .toList();
    }

    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void terminateSession(@PathVariable String id) {
        terminateSessionUseCase.execute(id);
    }
    @DeleteMapping("/sessions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void terminateAllOtherSessions(Authentication authentication, HttpServletRequest request) {
        String principalName = resolvePrincipalName(authentication);
        HttpSession session = request.getSession(false);
        String currentSessionId = session != null ? session.getId() : "";
        terminateAllSessionsUseCase.execute(principalName, currentSessionId);
    }

    private String resolvePrincipalName(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }
        return authentication.getName();
    }

    private String formatLastActivity(Instant lastAccessed, boolean isCurrent) {
        if (isCurrent) return "Active now";
        if (lastAccessed == null) return "Recently";
        Duration diff = Duration.between(lastAccessed, Instant.now());
        if (diff.toMinutes() < 1) return "Just now";
        if (diff.toMinutes() < 60) return diff.toMinutes() + " minutes ago";
        if (diff.toHours() < 24) return diff.toHours() + " hours ago";
        return diff.toDays() + " days ago";
    }

    private UserProfileResponse toProfileResponse(UserProfileResult result) {
        String fullName = (result.givenName() != null ? result.givenName() : "") +
                (result.familyName() != null && !result.familyName().isBlank() ? " " + result.familyName() : "");
        if (fullName.isBlank()) fullName = result.username();
        return new UserProfileResponse(
                result.uuid(),
                result.username(),
                result.email(),
                result.emailVerified(),
                result.givenName(),
                result.familyName(),
                fullName.trim(),
                result.nickname(),
                result.phoneNumber(),
                result.pictureUrl(),
                result.locale(),
                result.enabled(),
                result.hasPassword(),
                result.createdAt(),
                result.passwordChangedAt()
        );
    }

}