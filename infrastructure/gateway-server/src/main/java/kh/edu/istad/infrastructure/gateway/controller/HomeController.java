package kh.edu.istad.infrastructure.gateway.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser != null) {
            String username = oidcUser.getPreferredUsername() != null
                    ? oidcUser.getPreferredUsername()
                    : oidcUser.getName();
            return Map.of(
                    "status", "Login Successful",
                    "user", username,
                    "email", oidcUser.getEmail() != null ? oidcUser.getEmail() : "",
                    "logoutUrl", "http://localhost:9999/logout"
            );
        }
        return Map.of(
                "status", "Not logged in",
                "loginUrl", "http://localhost:9999/oauth2/authorization/front-bff-client"
        );
    }

    @GetMapping("/login")
    public Map<String, Object> login(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "error_description", required = false) String errorDescription,
            @RequestParam(value = "logout", required = false) String logout
    ) {
        // Successful logout response
        if (logout != null) {
            return Map.of(
                    "status", "Logout Successful",
                    "message", "You have been successfully logged out",
                    "loginUrl", "http://localhost:9999/oauth2/authorization/front-bff-client"
            );
        }

        // Authentication failure response
        return Map.of(
                "status", "Authentication Failed",
                "error", (error != null && !error.isBlank()) ? error : "authentication_failure",
                "description", (errorDescription != null && !errorDescription.isBlank()) ? errorDescription : "Token exchange or validation failed"
        );
    }

}