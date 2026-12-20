package kh.edu.istad.platform.iam.application.dto.command;

public record UnlinkSocialAccountCommand(
        String principal,
        String provider
) {}