package kh.edu.istad.platform.iam.application.usecase.auth;

import kh.edu.istad.platform.iam.application.port.out.EmailNotificationPort;
import kh.edu.istad.platform.iam.application.port.out.OtpStoragePort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.application.service.IamEmailTemplateBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class TwoFactorOtpUseCase {

    private final OtpStoragePort otpStoragePort;
    private final EmailNotificationPort emailNotificationPort;
    private final UserRepositoryPort userRepositoryPort;
    private static final Duration OTP_EXPIRATION = Duration.ofMinutes(5);

    @Value("${spring.security.oauth2.authorizationserver.issuer:http://localhost:9000}")
    private String issuerUrl;

    public void sendOtp(String username, String recipientEmail) {
        String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        otpStoragePort.saveOtp(username, otp, OTP_EXPIRATION);

        String givenName = userRepositoryPort.findByUsername(username)
                .map(User::getGivenName)
                .orElse(username);

        String timeTag = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                .withZone(java.time.ZoneId.of("Asia/Phnom_Penh"))
                .format(java.time.Instant.now());
        String subject = "Two-Factor Verification Code [" + timeTag + "] — ISTAD IAM";

        // String subject = "Two-Factor Verification Code — ISTAD IAM";
        String html = IamEmailTemplateBuilder.buildCodeEmail(
                "Two-Factor Verification",
                givenName,
                "Use the 6-digit security code below to complete your sign-in or 2FA setup on ISTAD IAM.",
                null,
                "Two-Factor Code",
                otp,
                "Expires in 5 minutes",
                null,
                null,
                "If you did not request this code, someone may have your password. Please change your password immediately."
        );

        //emailNotificationPort.sendSecurityNotice(recipientEmail, subject, html);
        // ប្ដូរពី sendSecurityNotice(...) ទៅ៖
        emailNotificationPort.sendHtmlEmail(recipientEmail, subject, html);
        log.info("2FA OTP sent to {} for user {}", recipientEmail, username);
    }

    public boolean verifyOtp(String username, String submittedOtp) {
        String storedOtp = otpStoragePort.getOtp(username);
        String cleanOtp = submittedOtp != null ? submittedOtp.trim() : "";

        if (storedOtp == null) {
            log.warn("2FA OTP expired or not found in Redis for user: {}", username);
            return false;
        }
        if (!storedOtp.equals(cleanOtp)) {
            log.warn("2FA OTP mismatch for user '{}': expected='{}', got='{}'", username, storedOtp, cleanOtp);
            return false;
        }

        otpStoragePort.deleteOtp(username);
        return true;
    }

    public boolean enableTwoFactor(String username, String submittedOtp) {
        String storedOtp = otpStoragePort.getOtp(username);
        String cleanOtp = submittedOtp != null ? submittedOtp.trim() : "";

        if (storedOtp == null || !storedOtp.equals(cleanOtp)) {
            log.warn("Enable 2FA failed for user '{}': expected='{}', got='{}'", username, storedOtp, cleanOtp);
            return false;
        }

        User user = userRepositoryPort.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setTwoFactorEnabled(true);
        userRepositoryPort.save(user);

        // Delete OTP only after user is updated in DB
        otpStoragePort.deleteOtp(username);

        String securityUrl = issuerUrl.replaceAll("/$", "") + "/account/security";
        String html = IamEmailTemplateBuilder.buildNoticeEmail(
                "Two-Factor Authentication Enabled",
                user.getGivenName(),
                "SECURITY ACTIVE",
                "#ecfdf5",
                "#047857",
                "Two-Factor Authentication (2FA) is now enabled on your ISTAD IAM account. Every sign-in will require a 6-digit email verification code.",
                "Manage Security Settings",
                securityUrl
        );

        try {
            emailNotificationPort.sendHtmlEmail(
                    user.getEmail(),
                    "Two-Factor Authentication Enabled — ISTAD IAM",
                    html
            );
        } catch (Exception ex) {
            log.warn("2FA enabled for {}, but confirmation email failed: {}", username, ex.getMessage());
        }
        return true;
    }

//    public boolean enableTwoFactor(String username, String submittedOtp) {
//        if (!verifyOtp(username, submittedOtp)) {
//            return false;
//        }
//
//        User user = userRepositoryPort.findByUsername(username)
//                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
//        user.setTwoFactorEnabled(true);
//        userRepositoryPort.save(user);
//
//        String securityUrl = issuerUrl.replaceAll("/$", "") + "/account/security";
//        String html = IamEmailTemplateBuilder.buildNoticeEmail(
//                "Two-Factor Authentication Enabled",
//                user.getGivenName(),
//                "SECURITY ACTIVE",
//                "#ecfdf5",
//                "#047857",
//                "Two-Factor Authentication (2FA) is now enabled on your ISTAD IAM account. Every sign-in will require a 6-digit email verification code.",
//                "Manage Security Settings",
//                securityUrl
//        );
//
//        emailNotificationPort.sendHtmlEmail(
//                user.getEmail(),
//                "Two-Factor Authentication Enabled — ISTAD IAM",
//                html
//        );
//        return true;
//    }

    public void disableTwoFactor(String username) {
        User user = userRepositoryPort.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setTwoFactorEnabled(false);
        userRepositoryPort.save(user);

        String securityUrl = issuerUrl.replaceAll("/$", "") + "/account/security";
        String html = IamEmailTemplateBuilder.buildNoticeEmail(
                "Two-Factor Authentication Disabled",
                user.getGivenName(),
                "SECURITY ALERT",
                "#fef2f2",
                "#b91c1c",
                "Two-Factor Authentication (2FA) has been turned off for your ISTAD IAM account.",
                "Review Security Settings",
                securityUrl
        );
        emailNotificationPort.sendHtmlEmail(user.getEmail(), "Two-Factor Authentication Disabled — ISTAD IAM", html);
    }

    public boolean isTwoFactorEnabled(String username) {
        return userRepositoryPort.findByUsername(username)
                .map(User::isTwoFactorEnabled)
                .orElse(false);
    }
}