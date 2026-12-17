package kh.edu.istad.platform.iam.application.usecase.auth;

import kh.edu.istad.platform.iam.application.port.out.EmailNotificationPort;
import kh.edu.istad.platform.iam.application.port.out.OtpStoragePort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Year;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailVerificationUseCase {

    private final OtpStoragePort otpStoragePort;
    private final EmailNotificationPort emailNotificationPort;
    private final UserRepositoryPort userRepositoryPort;

    @Value("${spring.security.oauth2.authorizationserver.issuer:http://localhost:9000}")
    private String issuerUrl;

    private static final Duration OTP_EXPIRATION = Duration.ofMinutes(15);
    private static final String REDIS_KEY_PREFIX = "istad:verify:otp:";

    public void sendVerificationOtp(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepositoryPort.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
        if (user.isEmailVerified()) {
            throw new IllegalStateException("Email is already verified");
        }
        String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        String redisKey = REDIS_KEY_PREFIX + normalizedEmail;
        otpStoragePort.saveOtp(redisKey, otp, OTP_EXPIRATION);
        String verifyUrl = issuerUrl.replaceAll("/$", "")
                + "/verify-email?email=" + URLEncoder.encode(normalizedEmail, StandardCharsets.UTF_8);
        String subject = "Verify your email address — ISTAD IAM";
        String htmlContent = buildVerificationEmailHtml(user.getGivenName(), normalizedEmail, otp, verifyUrl);
        try {
            emailNotificationPort.sendHtmlEmail(normalizedEmail, subject, htmlContent);
            log.info("Email verification OTP sent to {}", normalizedEmail);
        } catch (RuntimeException ex) {
            otpStoragePort.deleteOtp(redisKey);
            throw ex;
        }
    }

    public boolean verifyEmailOtp(String email, String submittedOtp) {
        String normalizedEmail = email.trim().toLowerCase();
        String storedOtp = otpStoragePort.getOtp(REDIS_KEY_PREFIX + normalizedEmail);
        if (storedOtp == null || !storedOtp.equals(submittedOtp.trim())) {
            return false;
        }
        User user = userRepositoryPort.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
        user.setEmailVerified(true);
        user.setEnabled(true);
        userRepositoryPort.save(user);
        otpStoragePort.deleteOtp(REDIS_KEY_PREFIX + normalizedEmail);
        log.info("Email verified successfully for user: {}", user.getUsername());
        return true;
    }

    private String buildVerificationEmailHtml(String givenName, String email, String otp, String verifyUrl) {
        String safeName = escapeHtml(givenName != null && !givenName.isBlank() ? givenName : "there");
        String safeEmail = escapeHtml(email);
        int year = Year.now().getValue();
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <title>Verify your email</title>
                </head>
                <body style="margin:0; padding:0; background-color:#f8fafc; font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; color:#0f172a;">
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background-color:#f8fafc; padding:36px 16px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:520px; background-color:#ffffff; border:1px solid #e2e8f0; border-radius:16px; overflow:hidden; box-shadow:0 4px 16px rgba(15,23,42,0.04);">
                          
                          <!-- Brand Header (#10153f matching AuthLayout) -->
                          <tr>
                            <td style="background-color:#10153f; padding:24px 32px;">
                              <table role="presentation" cellspacing="0" cellpadding="0">
                                <tr>
                                  <td style="width:44px; height:44px; background-color:#ffffff; border-radius:9999px; padding:2px; text-align:center; vertical-align:middle;">
                                    <img src="https://res.cloudinary.com/dsmqsivcj/image/upload/w_128,h_128,c_fit/v1780286128/c4lgj7uipplt47mergga.png" alt="ISTAD" width="40" height="40" style="display:block;width:40px;height:40px;border-radius:9999px;border:0;" />
                                  </td>
                                  <td style="padding-left:14px;">
                                    <div style="color:#ffffff; font-size:17px; font-weight:700; letter-spacing:-0.2px;">ISTAD IAM</div>
                                    <div style="color:#a5b4fc; font-size:12px; font-weight:500;">Identity &amp; Access Management</div>
                                  </td>
                                </tr>
                              </table>
                            </td>
                          </tr>                          
                          
                          <!-- Body Content -->
                          <tr>
                            <td style="padding:32px;">
                              <h1 style="margin:0 0 10px 0; font-size:22px; font-weight:700; color:#0f172a; letter-spacing:-0.3px;">
                                Verify your email address
                              </h1>
                              <p style="margin:0 0 20px 0; font-size:14px; line-height:1.6; color:#475569;">
                                Hello <strong style="color:#0f172a;">%s</strong>,<br/>
                                Welcome to <strong>ISTAD IAM</strong>! Enter the 6-digit verification code below to confirm <span style="color:#4f46e5; font-weight:600;">%s</span> and activate your account.
                              </p>
                              <!-- Highlighted OTP Card -->
                              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="margin:24px 0; background-color:#f1f5f9; border:1px dashed #cbd5e1; border-radius:12px;">
                                <tr>
                                  <td align="center" style="padding:20px 16px;">
                                    <div style="font-size:11px; font-weight:700; text-transform:uppercase; letter-spacing:1.2px; color:#64748b; margin-bottom:8px;">
                                      Verification Code
                                    </div>
                                    <div style="font-family:'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace; font-size:34px; font-weight:800; letter-spacing:10px; color:#10153f; padding-left:10px;">
                                      %s
                                    </div>
                                    <div style="margin-top:10px; font-size:12px; color:#64748b;">
                                      Expires in <strong style="color:#0f172a;">15 minutes</strong>
                                    </div>
                                  </td>
                                </tr>
                              </table>
                              <!-- Primary CTA Button -->
                              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="margin:24px 0 18px 0;">
                                <tr>
                                  <td align="center">
                                    <a href="%s" target="_blank" style="display:inline-block; background-color:#4f46e5; color:#ffffff; text-decoration:none; font-size:14px; font-weight:600; padding:12px 28px; border-radius:10px;">
                                      Verify Email Account &rarr;
                                    </a>
                                  </td>
                                </tr>
                              </table>
                              <p style="margin:0; font-size:12px; line-height:1.6; color:#64748b;">
                                If you did not create an ISTAD IAM account, you can safely ignore this email. Never share this code with anyone.
                              </p>
                            </td>
                          </tr>
                          <!-- Footer -->
                          <tr>
                            <td style="background-color:#f8fafc; border-top:1px solid #e2e8f0; padding:18px 32px; text-align:center;">
                              <p style="margin:0; font-size:11px; color:#94a3b8;">
                                &copy; %d ISTAD Identity &amp; Access Management. Secured with OAuth 2.1 &amp; OIDC.
                              </p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(safeName, safeEmail, otp, verifyUrl, year);
    }

    private String escapeHtml(String input) {
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}