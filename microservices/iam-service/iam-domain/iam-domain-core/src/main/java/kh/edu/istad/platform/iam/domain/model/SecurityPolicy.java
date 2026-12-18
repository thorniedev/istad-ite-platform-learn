package kh.edu.istad.platform.iam.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecurityPolicy {

    private int minPasswordLength;
    private boolean requireUppercase;
    private boolean requireLowercase;
    private boolean requireNumbers;
    private boolean requireSpecialChars;
    private int maxFailedAttempts;
    private int lockoutDurationMinutes;
    private int passwordExpiryDays;

    public static SecurityPolicy defaultPolicy() {
        return SecurityPolicy.builder()
                .minPasswordLength(8)
                .requireUppercase(true)
                .requireLowercase(true)
                .requireNumbers(true)
                .requireSpecialChars(true)
                .maxFailedAttempts(5)
                .lockoutDurationMinutes(15)
                .passwordExpiryDays(90)
                .build();
    }

    public void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (password.length() < minPasswordLength) {
            throw new IllegalArgumentException("Password must be at least " + minPasswordLength + " characters long.");
        }
        if (requireUppercase && !password.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("Password must contain at least one uppercase letter (A-Z).");
        }
        if (requireLowercase && !password.matches(".*[a-z].*")) {
            throw new IllegalArgumentException("Password must contain at least one lowercase letter (a-z).");
        }
        if (requireNumbers && !password.matches(".*[0-9].*")) {
            throw new IllegalArgumentException("Password must contain at least one numeric digit (0-9).");
        }
        if (requireSpecialChars && !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            throw new IllegalArgumentException("Password must contain at least one special character (!@#$%^&*...).");
        }
    }
}