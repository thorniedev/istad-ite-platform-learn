package kh.edu.istad.platform.iam.application.dto.command;

public record ChangePasswordCommand(
        String principal,
        String currentPassword,
        String newPassword,
        String confirmPassword
) {}