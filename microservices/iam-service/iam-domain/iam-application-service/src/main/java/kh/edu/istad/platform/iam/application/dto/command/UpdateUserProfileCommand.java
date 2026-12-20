package kh.edu.istad.platform.iam.application.dto.command;

public record UpdateUserProfileCommand(
        String principal,
        String givenName,
        String familyName,
        String nickname,
        String phoneNumber,
        String locale,
        String pictureUrl
) {}