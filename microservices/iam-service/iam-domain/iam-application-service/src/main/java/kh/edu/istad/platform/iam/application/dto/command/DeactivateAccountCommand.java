package kh.edu.istad.platform.iam.application.dto.command;

public record DeactivateAccountCommand(
        String principal,
        String reason
) {}