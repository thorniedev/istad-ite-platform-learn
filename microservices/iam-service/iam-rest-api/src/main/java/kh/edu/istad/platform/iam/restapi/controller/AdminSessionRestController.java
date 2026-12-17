package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.admin.AdminTerminateSessionUseCase;
import kh.edu.istad.platform.iam.application.usecase.admin.AdminTerminateUserSessionsUseCase;
import kh.edu.istad.platform.iam.application.usecase.admin.GetAllActiveSessionsUseCase;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.restapi.dto.AdminSessionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/sessions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or isAuthenticated()")
public class AdminSessionRestController {

    private final GetAllActiveSessionsUseCase getAllActiveSessionsUseCase;
    private final AdminTerminateSessionUseCase adminTerminateSessionUseCase;
    private final AdminTerminateUserSessionsUseCase adminTerminateUserSessionsUseCase;
    private final UserRepositoryPort userRepositoryPort;

    @GetMapping
    public List<AdminSessionResponse> getAllSessions(Authentication authentication, HttpServletRequest request) {
        HttpSession currentSession = request.getSession(false);
        String currentSessionId = currentSession != null ? currentSession.getId() : "";

        List<UserSessionResult> sessions = getAllActiveSessionsUseCase.execute();

        Map<String, User> userCache = userRepositoryPort.findAll().stream()
                .collect(Collectors.toMap(User::getUsername, u -> u, (u1, u2) -> u1));

        return sessions.stream().map(s -> {
            User u = userCache.get(s.principal());
            String displayName = u != null ? u.getFullName() : s.principal();
            String email = u != null ? u.getEmail() : "";
            boolean isCurrent = s.id().equals(currentSessionId);
            return new AdminSessionResponse(
                    s.id(),
                    s.principal(),
                    displayName,
                    email,
                    s.browser(),
                    s.os(),
                    s.deviceType(),
                    s.ipAddress(),
                    s.location(),
                    s.creationTime(),
                    s.lastAccessedTime(),
                    isCurrent
            );
        }).toList();
    }

    @DeleteMapping("/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void terminateSession(
            @PathVariable String sessionId,
            @RequestParam(required = false) String targetUser,
            Authentication authentication,
            HttpServletRequest request
    ) {
        String admin = authentication != null ? authentication.getName() : "admin";
        adminTerminateSessionUseCase.execute(sessionId, admin, targetUser, extractIp(request));
    }

    @DeleteMapping("/user/{username}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void terminateAllUserSessions(
            @PathVariable String username,
            Authentication authentication,
            HttpServletRequest request
    ) {
        String admin = authentication != null ? authentication.getName() : "admin";
        adminTerminateUserSessionsUseCase.execute(username, admin, extractIp(request));
    }

    private String extractIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            return xf.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }
}