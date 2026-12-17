package kh.edu.istad.platform.iam.application.usecase.user;

import kh.edu.istad.platform.iam.application.dto.command.RegisterUserCommand;
import kh.edu.istad.platform.iam.application.dto.result.UserResult;
import kh.edu.istad.platform.iam.application.port.out.PasswordHasherPort;
import kh.edu.istad.platform.iam.application.port.out.RoleRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.SecurityPolicyRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.auth.EmailVerificationUseCase;
import kh.edu.istad.platform.iam.domain.model.Role;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RegisterUserUseCase {
    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordHasherPort passwordHasher;
    private final EmailVerificationUseCase emailVerificationUseCase;
    private final SecurityPolicyRepositoryPort securityPolicyRepositoryPort;

    @Transactional
    public UserResult execute(RegisterUserCommand command) {
        if (!command.password().equals(command.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        // Validate password against active System Security Policy
        securityPolicyRepositoryPort.getPolicy().validatePassword(command.password());

        String normalizedUsername = command.username().trim();

        String normalizedEmail = command.email().trim().toLowerCase();

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email already exists");
        }
        Role defaultRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Default USER role not configured"));
        Instant now = Instant.now();
        User user = User.builder()
                .uuid(UUID.randomUUID())
                .username(normalizedUsername)
                .email(normalizedEmail)
                .emailVerified(false)
                .passwordHash(passwordHasher.encode(command.password()))
                .givenName(command.givenName().trim())
                .familyName(command.familyName().trim())
                .locale(command.locale() != null ? command.locale() : "en")
                .enabled(false) // Required: disabled until email is verified
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .createdAt(now)
                .createdBy("SELF_REGISTER")
                .updatedAt(now)
                .updatedBy("SELF_REGISTER")
                .build();
        UserRole userRole = UserRole.builder()
                .role(defaultRole)
                .assignedAt(now)
                .assignedBy("SYSTEM")
                .build();
        user.getRoles().add(userRole);
        User savedUser = userRepository.save(user);

        // No try-catch: if sending email fails, @Transactional rolls back the DB insert automatically
        emailVerificationUseCase.sendVerificationOtp(savedUser.getEmail());

        return UserResult.from(savedUser);
    }

    /*
    public UserResult execute(RegisterUserCommand command) {
        if (!command.password().equals(command.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (userRepository.existsByUsername(command.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(command.email().toLowerCase())) {
            throw new IllegalArgumentException("Email already exists");
        }
        Role defaultRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Default USER role not configured"));
        Instant now = Instant.now();
        User user = User.builder()
                .uuid(UUID.randomUUID())
                .username(command.username())
                .email(command.email().toLowerCase())
                .emailVerified(false)
                .passwordHash(passwordHasher.encode(command.password()))
                .givenName(command.givenName())
                .familyName(command.familyName())
                .locale(command.locale() != null ? command.locale() : "en")
                .enabled(false) // Required: disabled until email is verified
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .createdAt(now)
                .createdBy("SELF_REGISTER")
                .updatedAt(now)
                .updatedBy("SELF_REGISTER")
                .build();
        UserRole userRole = UserRole.builder()
                .role(defaultRole)
                .assignedAt(now)
                .assignedBy("SYSTEM")
                .build();
        user.getRoles().add(userRole);
        User savedUser = userRepository.save(user);

        // Send 6-digit OTP verification email via Gmail SMTP
        try {
            emailVerificationUseCase.sendVerificationOtp(savedUser.getEmail());
        } catch (Exception ex) {
            // Log warning if email fails, allowing user to resend from UI
            log.error("Failed to send verification email to {}: {}", savedUser.getEmail(), ex.getMessage(), ex);
        }

        return UserResult.from(savedUser);
    }
    */
}