package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import kh.edu.istad.platform.iam.application.dto.command.RegisterUserCommand;
import kh.edu.istad.platform.iam.application.dto.result.UserResult;
import kh.edu.istad.platform.iam.application.usecase.auth.EmailVerificationUseCase;
import kh.edu.istad.platform.iam.application.usecase.auth.ForgotPasswordUseCase;
import kh.edu.istad.platform.iam.application.usecase.user.RegisterUserUseCase;
import kh.edu.istad.platform.iam.restapi.dto.RegisterUserRequest;
import kh.edu.istad.platform.iam.restapi.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kh.edu.istad.platform.iam.application.usecase.auth.TwoFactorOtpUseCase;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import java.util.List;
import java.util.Map;

@RestController
//@RequestMapping("/api/auth")
@RequestMapping({"/api/v1/auth", "/api/auth"})
@RequiredArgsConstructor
public class AuthRestController {

    private final RegisterUserUseCase registerUserUseCase;
    private final EmailVerificationUseCase emailVerificationUseCase;
    private final TwoFactorOtpUseCase twoFactorOtpUseCase;
    private final UserDetailsService userDetailsService;
    private final ForgotPasswordUseCase forgotPasswordUseCase;

    public record VerifyEmailRequest(@NotBlank @Email String email, @NotBlank String code) {}
    public record ResendVerificationRequest(@NotBlank @Email String email) {}
    public record VerifyTwoFactorLoginRequest(@NotBlank String code) {}

    public record ForgotPasswordRequest(@NotBlank @Email String email) {}
    public record ResetPasswordRequest(
            @NotBlank @Email String email,
            @NotBlank String code,
            @NotBlank String newPassword,
            @NotBlank String confirmPassword
    ) {}


    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        forgotPasswordUseCase.sendResetOtp(request.email());
        return ResponseEntity.ok(Map.of(
                "message", "If an account exists for this email, a 6-digit reset code has been sent."
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        forgotPasswordUseCase.resetPassword(
                request.email(),
                request.code(),
                request.newPassword(),
                request.confirmPassword()
        );
        return ResponseEntity.ok(Map.of(
                "message", "Password reset successfully! You can now sign in."
        ));
    }


    @GetMapping("/2fa/pending")
    public ResponseEntity<?> getPendingTwoFactor(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("PENDING_2FA_USERNAME") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("pending", false));
        }
        String email = (String) session.getAttribute("PENDING_2FA_EMAIL");
        return ResponseEntity.ok(Map.of(
                "pending", true,
                "email", maskEmail(email)
        ));
    }

    @PostMapping("/2fa/verify-login")
    public ResponseEntity<?> verifyTwoFactorLogin(
            @Valid @RequestBody VerifyTwoFactorLoginRequest body,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("PENDING_2FA_USERNAME") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "2FA session expired. Please sign in again."));
        }

        String username = (String) session.getAttribute("PENDING_2FA_USERNAME");
        if (!twoFactorOtpUseCase.verifyOtp(username, body.code())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid or expired 2FA code."));
        }

        // Complete authentication and save SecurityContext to Redis session
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        var auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);

        session.removeAttribute("PENDING_2FA_USERNAME");
        session.removeAttribute("PENDING_2FA_EMAIL");

        // Resume OAuth2 /oauth2/authorize or valid page only (ignore browser background probes)
        HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
        SavedRequest savedRequest = new HttpSessionRequestCache().getRequest(request, response);
        String redirectUrl = (savedRequest != null) ? savedRequest.getRedirectUrl() : "/account/overview";

        if (savedRequest != null) {
            String target = savedRequest.getRedirectUrl();
            if (!target.contains("/.well-known/")
                    && !target.contains("/favicon.ico")
                    && !target.contains("/api/")
                    && !target.contains("/error")) {
                redirectUrl = target;
            }
            requestCache.removeRequest(request, response);
        }

        return ResponseEntity.ok(Map.of("redirectUrl", redirectUrl));
    }

    @PostMapping("/2fa/resend-login")
    public ResponseEntity<?> resendTwoFactorLogin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("PENDING_2FA_USERNAME") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "2FA session expired. Please sign in again."));
        }
        String username = (String) session.getAttribute("PENDING_2FA_USERNAME");
        String email = (String) session.getAttribute("PENDING_2FA_EMAIL");
        twoFactorOtpUseCase.sendOtp(username, email);
        return ResponseEntity.ok(Map.of("message", "A new 2FA code has been sent to your email."));
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "";
        String[] parts = email.split("@", 2);
        String local = parts[0];
        String visible = local.length() <= 2 ? local.substring(0, 1) : local.substring(0, 2);
        return visible + "***@" + parts[1];
    }



    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterUserRequest request) {
        RegisterUserCommand command = new RegisterUserCommand(
                request.username(),
                request.email(),
                request.password(),
                request.confirmPassword(),
                request.givenName(),
                request.familyName(),
                request.locale()
        );
        UserResult result = registerUserUseCase.execute(command);
        return new UserResponse(
                result.uuid(),
                result.username(),
                result.email(),
                result.emailVerified(),
                result.givenName() + " " + result.familyName(),
                result.locale(),
                result.enabled(),
                null, // pictureUrl (null for newly registered user)
                List.of(new UserResponse.RoleSummaryDto(null, "USER")),
                result.createdAt(),
                result.createdAt()
        );
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        boolean verified = emailVerificationUseCase.verifyEmailOtp(request.email(), request.code());
        if (!verified) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", 400,
                    "message", "Invalid or expired verification code. Please check your email or request a new code."
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", 200,
                "message", "Email verified successfully! You can now sign in."
        ));
    }
    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        try {
            emailVerificationUseCase.sendVerificationOtp(request.email());
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "A new verification code has been sent to your email."
            ));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", 400,
                    "message", ex.getMessage()
            ));
        }
    }

}