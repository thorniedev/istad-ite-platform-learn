package kh.edu.istad.platform.iam.application.dto.result;

public record SecurityPolicy(
        int minPasswordLength,
        boolean requireUppercase,
        boolean requireLowercase,
        boolean requireNumbers,
        boolean requireSpecialChars,
        int maxFailedAttempts,
        int lockoutDurationMinutes,
        int passwordExpiryDays
) {
    public static SecurityPolicy defaultPolicy() {
        return new SecurityPolicy(
                8,      // min 8 characters
                true,   // require uppercase
                true,   // require lowercase
                true,   // require numbers
                true,   // require special chars (!@#$...)
                5,      // 5 failed attempts before lockout
                15,     // 15 minutes lockout
                90      // 90 days password expiry
        );
    }
}