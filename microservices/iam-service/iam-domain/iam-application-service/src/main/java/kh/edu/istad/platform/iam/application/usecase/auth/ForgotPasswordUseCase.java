package kh.edu.istad.platform.iam.application.usecase.auth;

import kh.edu.istad.platform.iam.application.port.out.*;
import kh.edu.istad.platform.iam.application.service.IamEmailTemplateBuilder;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class ForgotPasswordUseCase {

    private final UserRepositoryPort userRepository;
    private final OtpStoragePort otpStoragePort;
    private final EmailNotificationPort emailNotificationPort;
    private final PasswordHasherPort passwordHasher;
    private final SecurityPolicyRepositoryPort securityPolicyPort;
    private final UserSessionRepositoryPort userSessionRepository;
    private final OAuthTokenRevocationPort oauthTokenRevocationPort;

    private static final Duration OTP_TTL = Duration.ofMinutes(15);
    private static final Duration COOLDOWN_TTL = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 5;

    private static final String OTP_PREFIX = "istad:pwd:otp:";
    private static final String ATTEMPT_PREFIX = "istad:pwd:attempts:";
    private static final String COOLDOWN_PREFIX = "istad:pwd:cooldown:";

    public void sendResetOtp(String email) {
        String normalizedEmail = email.trim().toLowerCase();

        if (otpStoragePort.exists(COOLDOWN_PREFIX + normalizedEmail)) {
            throw new IllegalStateException("Please wait 60 seconds before requesting a new reset code.");
        }

        // Security best practice: do not reveal if email exists when silent,
        // or return quietly if not found
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);
        if (user == null) {
            otpStoragePort.setFlag(COOLDOWN_PREFIX + normalizedEmail, COOLDOWN_TTL);
            return;
        }

        String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        otpStoragePort.saveOtp(OTP_PREFIX + normalizedEmail, otp, OTP_TTL);
        otpStoragePort.deleteOtp(ATTEMPT_PREFIX + normalizedEmail);
        otpStoragePort.setFlag(COOLDOWN_PREFIX + normalizedEmail, COOLDOWN_TTL);

        String subject = "Reset your password — ISTAD IAM";
        String html = IamEmailTemplateBuilder.buildCodeEmail(
                "Reset your password",
                user.getGivenName(),
                "We received a request to reset the password for",
                normalizedEmail,
                "Password Reset Code",
                otp,
                "Expires in 15 minutes",
                null,
                null,
                "If you did not request a password reset, you can safely ignore this email. Your password will remain unchanged."
        );

//        String html = """
//                <div style="font-family:sans-serif;max-width:500px;margin:auto;padding:24px;border:1px solid #e2e8f0;border-radius:12px;">
//                  <div style="background:#10153f;color:#fff;padding:16px 20px;border-radius:8px;font-weight:bold;">
//                    ISTAD IAM — Password Reset
//                  </div>
//                  <p style="margin-top:20px;color:#334155;">Hello <b>%s</b>,</p>
//                  <p style="color:#475569;">Use the 6-digit verification code below to reset your password:</p>
//                  <div style="margin:20px 0;padding:16px;background:#f1f5f9;border-radius:10px;text-align:center;font-size:30px;font-weight:800;letter-spacing:8px;color:#10153f;">
//                    %s
//                  </div>
//                  <p style="font-size:12px;color:#64748b;">This code expires in 15 minutes. If you didn't request this, ignore this email.</p>
//                </div>
//                """.formatted(user.getGivenName() != null ? user.getGivenName() : "there", otp);

        try {
            emailNotificationPort.sendHtmlEmail(normalizedEmail, subject, html);
            log.info("Password reset OTP sent to {}", normalizedEmail);
        } catch (RuntimeException ex) {
            otpStoragePort.deleteOtp(OTP_PREFIX + normalizedEmail);
            otpStoragePort.deleteOtp(COOLDOWN_PREFIX + normalizedEmail);
            throw ex;
        }
    }

    public void resetPassword(String email, String code, String newPassword, String confirmPassword) {
        String normalizedEmail = email.trim().toLowerCase();

        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        securityPolicyPort.getPolicy().validatePassword(newPassword);

        String storedOtp = otpStoragePort.getOtp(OTP_PREFIX + normalizedEmail);
        if (storedOtp == null) {
            throw new IllegalArgumentException("Verification code has expired. Please request a new one.");
        }

        if (!storedOtp.equals(code.trim())) {
            long attempts = otpStoragePort.incrementCounter(ATTEMPT_PREFIX + normalizedEmail, OTP_TTL);
            if (attempts >= MAX_ATTEMPTS) {
                otpStoragePort.deleteOtp(OTP_PREFIX + normalizedEmail);
                otpStoragePort.deleteOtp(ATTEMPT_PREFIX + normalizedEmail);
                throw new IllegalArgumentException("Too many invalid attempts. Please request a new code.");
            }
            throw new IllegalArgumentException("Invalid verification code (" + (MAX_ATTEMPTS - attempts) + " attempts left).");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));

        user.changePassword(passwordHasher.encode(newPassword));
        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        // Clean up OTP & revoke all old sessions/tokens
        otpStoragePort.deleteOtp(OTP_PREFIX + normalizedEmail);
        otpStoragePort.deleteOtp(ATTEMPT_PREFIX + normalizedEmail);
        userSessionRepository.terminateAllSessions(user.getUsername(), null);
        oauthTokenRevocationPort.revokeAllByPrincipal(user.getUsername());
    }
}