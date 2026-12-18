package kh.edu.istad.platform.iam.web.controller;

import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.user.GetUserAuthoritiesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthSessionController {

    private final UserRepositoryPort userRepositoryPort;
    private final GetUserAuthoritiesUseCase authoritiesUseCase;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("authenticated", false));
        }
        String username = authentication.getName();
        return userRepositoryPort.findByUsername(username)
                .map(user -> {
                    var auth = authoritiesUseCase.execute(user.getUuid());
                    Set<String> roles = auth.roles().stream().map(r -> r.name()).collect(Collectors.toSet());
                    return ResponseEntity.ok(Map.of(
                            "authenticated", true,
                            "uuid", user.getUuid().toString(),
                            "username", user.getUsername(),
                            "email", user.getEmail(),
                            "name", user.getFullName(),
                            "pictureUrl", user.getPictureUrl() != null ? user.getPictureUrl() : "",
                            "twoFactorEnabled", user.isTwoFactorEnabled(),
                            "roles", roles,
                            "permissions", auth.effectivePermissions()
                    ));
                })
                .orElseGet(() -> ResponseEntity.ok(Map.of(
                        "authenticated", true,
                        "username", username,
                        "name", username,
                        "roles", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet())
                )));
    }

}
