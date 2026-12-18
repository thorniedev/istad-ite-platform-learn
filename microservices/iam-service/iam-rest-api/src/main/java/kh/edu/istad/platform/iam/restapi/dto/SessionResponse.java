package kh.edu.istad.platform.iam.restapi.dto;

public record SessionResponse(
        String id,
        String browser,
        String os,
        String deviceType,
        String ip,
        String location,
        String lastActivity,
        boolean isCurrent
) {
}
