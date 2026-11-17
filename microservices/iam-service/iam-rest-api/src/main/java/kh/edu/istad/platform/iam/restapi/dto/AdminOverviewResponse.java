package kh.edu.istad.platform.iam.restapi.dto;

public record AdminOverviewResponse(
        long totalUsers,
        long activeUsers,
        long totalRoles,
        long totalPermissions,
        long totalClients
) {}