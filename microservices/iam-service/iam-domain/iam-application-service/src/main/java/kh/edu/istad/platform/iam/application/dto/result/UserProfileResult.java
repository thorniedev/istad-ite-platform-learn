package kh.edu.istad.platform.iam.application.dto.result;

import kh.edu.istad.platform.iam.domain.model.User;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResult(
        UUID uuid,
        String username,
        String email,
        boolean emailVerified,
        String givenName,
        String familyName,
        String nickname,
        String phoneNumber,
        String pictureUrl,
        String locale,
        boolean enabled,
        boolean hasPassword,
        Instant createdAt,
        Instant passwordChangedAt
) {
    public static UserProfileResult from(User user) {
        return new UserProfileResult(
                user.getUuid(),
                user.getUsername(),
                user.getEmail(),
                user.isEmailVerified(),
                user.getGivenName(),
                user.getFamilyName(),
                user.getNickname(),
                user.getPhoneNumber(),
                user.getPictureUrl(),
                user.getLocale(),
                user.isEnabled(),
                user.getPasswordHash() != null && !user.getPasswordHash().isBlank(),
                user.getCreatedAt(),
                user.getPasswordChangedAt()
        );
    }
}