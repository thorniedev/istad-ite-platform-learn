package kh.edu.istad.platform.iam.infrastructure.listener;

import jakarta.servlet.http.HttpServletRequest;
import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.LoginHistoryRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.SecurityPolicyRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@RequiredArgsConstructor
public class AuthenticationEventListener {

    private final LoginHistoryRepositoryPort loginHistoryPort;
    private final AuditLogRepositoryPort auditLogPort;
    private final UserRepositoryPort userRepository;
    private final SecurityPolicyRepositoryPort SecurityPolicyRepositoryPort;

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        HttpServletRequest request = getCurrentRequest();
        String ip = extractIp(request);
        String userAgent = request != null ? request.getHeader("User-Agent") : "Unknown";
        String browser = parseBrowser(userAgent);
        String os = parseOs(userAgent);

        // Reset failed attempts on successful login
        userRepository.findByUsernameOrEmail(username).ifPresent(user -> {
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
            user.setLastLoginAt(java.time.Instant.now());
            userRepository.save(user);
        });

        loginHistoryPort.recordLogin(
                username,
                ip,
                userAgent,
                browser,
                os,
                "Phnom Penh, Cambodia",
                true,
                null
        );

        auditLogPort.record(
                username,
                "LOGIN_SUCCESS",
                "AUTHENTICATION",
                username,
                "User signed in successfully from " + browser + " on " + os,
                ip
        );
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {

        String username = event.getAuthentication().getName();
        String reason = event.getException() != null ? event.getException().getMessage() : "Bad credentials";
        HttpServletRequest request = getCurrentRequest();
        String ip = extractIp(request);
        String userAgent = request != null ? request.getHeader("User-Agent") : "Unknown";
        String browser = parseBrowser(userAgent);
        String os = parseOs(userAgent);

        loginHistoryPort.recordLogin(
                username,
                ip,
                userAgent,
                browser,
                os,
                "Phnom Penh, Cambodia",
                false,
                reason
        );

        auditLogPort.record(
                username != null && !username.isBlank() ? username : "ANONYMOUS",
                "LOGIN_FAILED",
                "SECURITY",
                username,
                "Failed authentication attempt: " + reason,
                ip
        );

        // Enforce Brute-Force Account Lockout on bad credentials
        if (event instanceof org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent
                && username != null && !username.isBlank()) {
            userRepository.findByUsernameOrEmail(username).ifPresent(user -> {
                if (user.isAccountNonLocked()) {
                    var policy = SecurityPolicyRepositoryPort.getPolicy();
                    int attempts = user.getFailedLoginAttempts() + 1;
                    user.setFailedLoginAttempts(attempts);

                    if (attempts >= policy.getMaxFailedAttempts()) {
                        user.setAccountNonLocked(false);
                        user.setLockedUntil(java.time.Instant.now()
                                .plus(java.time.Duration.ofMinutes(policy.getLockoutDurationMinutes())));
                        auditLogPort.record(
                                "SYSTEM",
                                "ACCOUNT_LOCKED",
                                "SECURITY",
                                user.getUsername(),
                                "Account locked for " + policy.getLockoutDurationMinutes()
                                        + " minutes after " + attempts + " failed login attempts",
                                ip
                        );
                    }
                    userRepository.save(user);
                }
            });
        }
    }

    private HttpServletRequest getCurrentRequest() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            return servletAttrs.getRequest();
        }
        return null;
    }

    private String extractIp(HttpServletRequest request) {
        if (request == null) return "127.0.0.1";
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }

    private String parseBrowser(String ua) {
        if (ua == null) return "Web Browser";
        if (ua.contains("Edg/")) return "Microsoft Edge";
        if (ua.contains("Chrome/")) return "Google Chrome";
        if (ua.contains("Firefox/")) return "Mozilla Firefox";
        if (ua.contains("Safari/") && !ua.contains("Chrome/")) return "Apple Safari";
        return "Web Browser";
    }

    private String parseOs(String ua) {
        if (ua == null) return "Unknown OS";
        if (ua.contains("Macintosh") || ua.contains("Mac OS X")) return "macOS";
        if (ua.contains("Windows")) return "Windows";
        if (ua.contains("Linux")) return "Linux";
        if (ua.contains("Android")) return "Android";
        if (ua.contains("iPhone") || ua.contains("iPad")) return "iOS";
        return "Unknown OS";
    }
}