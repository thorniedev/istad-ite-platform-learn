package kh.edu.istad.platform.iam.restapi.controller;

import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.auth.TwoFactorOtpUseCase;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth/2fa")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class TwoFactorRestController {

    private final TwoFactorOtpUseCase twoFactorOtpUseCase;
    private final UserRepositoryPort userRepositoryPort;

    @GetMapping("/status")
    public Map<String, Object> getStatus(Authentication authentication) {
        String username = authentication.getName();
        boolean enabled = twoFactorOtpUseCase.isTwoFactorEnabled(username);
        return Map.of("twoFactorEnabled", enabled);
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendOtp(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepositoryPort.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        twoFactorOtpUseCase.sendOtp(username, user.getEmail());
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "2FA verification code sent to " + user.getEmail()
        ));
    }

    @PostMapping("/enable")
    public ResponseEntity<Map<String, Object>> enableTwoFactor(
            Authentication authentication,
            @RequestBody Map<String, String> body
    ) {
        String username = authentication.getName();
        String code = body.get("code");
        if (code == null || code.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Verification code is required"));
        }

        boolean success = twoFactorOtpUseCase.enableTwoFactor(username, code);
        if (success) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "twoFactorEnabled", true,
                    "message", "Two-factor authentication enabled successfully!"
            ));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "success", false,
                    "error", "Invalid or expired verification code"
            ));
        }
    }

    @PostMapping("/disable")
    public ResponseEntity<Map<String, Object>> disableTwoFactor(Authentication authentication) {
        String username = authentication.getName();
        twoFactorOtpUseCase.disableTwoFactor(username);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "twoFactorEnabled", false,
                "message", "Two-factor authentication disabled"
        ));
    }
}