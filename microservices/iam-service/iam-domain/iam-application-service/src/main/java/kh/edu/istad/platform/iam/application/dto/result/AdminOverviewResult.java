package kh.edu.istad.platform.iam.application.dto.result;

public record AdminOverviewResult(
        long totalUsers,
        long activeUsers,
        long totalRoles,
        long totalPermissions,
        long totalClients
) {}