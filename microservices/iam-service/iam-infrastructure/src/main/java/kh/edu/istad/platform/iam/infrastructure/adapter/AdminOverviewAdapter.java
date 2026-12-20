package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.dto.result.AdminOverviewResult;
import kh.edu.istad.platform.iam.application.port.out.AdminOverviewQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminOverviewAdapter implements AdminOverviewQueryPort {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public AdminOverviewResult getOverviewMetrics() {
        long totalUsers = queryCount("SELECT count(*) FROM users WHERE is_deleted = false");
        long activeUsers = queryCount("SELECT count(*) FROM users WHERE enabled = true AND is_deleted = false");
        long totalRoles = queryCount("SELECT count(*) FROM roles WHERE is_deleted = false");
        long totalPermissions = queryCount("SELECT count(*) FROM permissions WHERE is_deleted = false");
        long totalClients = queryCount("SELECT count(*) FROM oauth2_registered_client");

        return new AdminOverviewResult(
                totalUsers,
                activeUsers,
                totalRoles,
                totalPermissions,
                totalClients
        );
    }

    private long queryCount(String sql) {
        try {
            Long count = jdbcTemplate.queryForObject(sql, Long.class);
            return count != null ? count : 0;
        } catch (Exception ex) {
            return 0;
        }
    }
}