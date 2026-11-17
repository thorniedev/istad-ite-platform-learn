package kh.edu.istad.platform.iam.infrastructure.listener;

import jakarta.servlet.http.HttpServletRequest;
import kh.edu.istad.platform.iam.application.port.out.LoginHistoryRepositoryPort;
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

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        HttpServletRequest request = getCurrentRequest();
        String ip = extractIp(request);
        String userAgent = request != null ? request.getHeader("User-Agent") : "Unknown";

        loginHistoryPort.recordLogin(
                username,
                ip,
                userAgent,
                parseBrowser(userAgent),
                parseOs(userAgent),
                "Phnom Penh, Cambodia",
                true,
                null
        );
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        String username = event.getAuthentication().getName();
        String reason = event.getException() != null ? event.getException().getMessage() : "Bad credentials";
        HttpServletRequest request = getCurrentRequest();
        String ip = extractIp(request);
        String userAgent = request != null ? request.getHeader("User-Agent") : "Unknown";

        loginHistoryPort.recordLogin(
                username,
                ip,
                userAgent,
                parseBrowser(userAgent),
                parseOs(userAgent),
                "Phnom Penh, Cambodia",
                false,
                reason
        );
    }

    private HttpServletRequest getCurrentRequest() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            return servletAttrs.getRequest();
        }
        return null;
    }

    private String extractIp(HttpServletRequest req) {
        if (req == null) return "127.0.0.1";
        String xf = req.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) return xf.split(",")[0].trim();
        return req.getRemoteAddr() != null ? req.getRemoteAddr() : "127.0.0.1";
    }

    private String parseBrowser(String ua) {
        if (ua == null) return "Web Browser";
        if (ua.contains("Chrome/")) return "Chrome";
        if (ua.contains("Firefox/")) return "Firefox";
        if (ua.contains("Safari/") && !ua.contains("Chrome")) return "Safari";
        return "Web Browser";
    }

    private String parseOs(String ua) {
        if (ua == null) return "Unknown OS";
        if (ua.contains("Mac OS X")) return "macOS";
        if (ua.contains("Windows NT")) return "Windows";
        if (ua.contains("Android")) return "Android";
        if (ua.contains("iPhone") || ua.contains("iPad")) return "iOS";
        return "Linux";
    }
}