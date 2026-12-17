package kh.edu.istad.platform.iam.restapi.dto;

public record AdminResetPasswordResponse(
        String email,
        String tempPassword,
        String message
) {}