package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.port.out.EmailNotificationPort;
import kh.edu.istad.platform.iam.application.port.out.PasswordHasherPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.service.IamEmailTemplateBuilder;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminResetPasswordUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;
    private final EmailNotificationPort emailNotificationPort;

    @Value("${spring.security.oauth2.authorizationserver.issuer:http://localhost:9000}")
    private String issuerUrl;

    public record Result(String email, String tempPassword) {}

    public Result execute(UUID userUuid) {
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new IllegalArgumentException("User not found with UUID: " + userUuid));

        // Generate a secure temporary password satisfying password complexity policy
        String tempPassword = generateSecureTempPassword();

        // Update password and audit timestamp
        user.setPasswordHash(passwordHasher.encode(tempPassword));
        user.setPasswordChangedAt(Instant.now());
        user.setFailedLoginAttempts(0);
        user.setAccountNonLocked(true);
        userRepository.save(user);

        // Send email notice to user
        //String subject = "[ISTAD IAM] Your Account Password Has Been Reset";
        String loginUrl = issuerUrl.replaceAll("/$", "") + "/login";
        String subject = "Your Account Password Has Been Reset — ISTAD IAM";
        String messageBody = IamEmailTemplateBuilder.buildCodeEmail(
                "Temporary Password Issued",
                user.getGivenName() != null ? user.getGivenName() : user.getUsername(),
                "An administrator has reset your ISTAD IAM password for",
                user.getEmail(),
                "Temporary Password",
                tempPassword,
                "Change immediately after signing in",
                "Sign In Now",
                loginUrl,
                "After signing in, go to Password & Security in your account portal to set a new personal password."
        );

        emailNotificationPort.sendHtmlEmail(user.getEmail(), subject, messageBody);
        log.info("Admin password reset executed for user email: {}", user.getEmail());

        return new Result(user.getEmail(), tempPassword);
    }

    private String generateSecureTempPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder("Temp#");
        for (int i = 0; i < 7; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        sb.append("!");
        return sb.toString();
    }
}