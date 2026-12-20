package kh.edu.istad.platform.iam.infrastructure.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

@Component
public class SessionMetadataFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            if (session.getAttribute("ipAddress") == null) {
                String ip = extractClientIp(request);
                String userAgent = request.getHeader("User-Agent");
                session.setAttribute("ipAddress", ip);
                session.setAttribute("userAgent", userAgent != null ? userAgent : "Unknown");
                session.setAttribute("browser", parseBrowser(userAgent));
                session.setAttribute("os", parseOs(userAgent));
                session.setAttribute("deviceType", parseDeviceType(userAgent));
                session.setAttribute("location", "Phnom Penh, Cambodia");
            }
            session.setAttribute("lastActivity", Instant.now().toString());
        }

        filterChain.doFilter(request, response);
    }

    private String extractClientIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            return xf.split(",")[0].trim();
        }
        String remoteAddr = request.getRemoteAddr();
        return (remoteAddr != null && !remoteAddr.isBlank()) ? remoteAddr : "127.0.0.1";
    }

    private String parseBrowser(String ua) {
        if (ua == null) return "Web Browser";
        if (ua.contains("Edg/")) return "Microsoft Edge";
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
        if (ua.contains("Linux")) return "Linux";
        return "Unknown OS";
    }
    private String parseDeviceType(String ua) {
        if (ua == null) return "desktop";
        if (ua.contains("Mobile") || ua.contains("Android") || ua.contains("iPhone")) return "mobile";
        return "desktop";
    }

}
