package kh.edu.istad.platform.iam.persistence.adapter;

import kh.edu.istad.platform.iam.application.dto.result.AuditLogResult;
import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuditLogPersistenceAdapter implements AuditLogRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void record(String actor, String action, String category, String targetUser, String details, String ip) {
        String sql = "INSERT INTO audit_logs (uuid, actor, action, category, target_user, details, ip_address, timestamp) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        jdbcTemplate.update(sql, UUID.randomUUID(), actor, action, category, targetUser, details, ip);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogResult> findByTargetUser(String username) {
        String sql = "SELECT uuid, actor, action, category, target_user, details, ip_address, timestamp " +
                "FROM audit_logs WHERE target_user = ? OR actor = ? ORDER BY timestamp DESC LIMIT 50";
        return jdbcTemplate.query(sql, this::mapRow, username, username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogResult> findAll() {
        String sql = "SELECT uuid, actor, action, category, target_user, details, ip_address, timestamp " +
                "FROM audit_logs ORDER BY timestamp DESC LIMIT 100";
        return jdbcTemplate.query(sql, this::mapRow);
    }

    private AuditLogResult mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new AuditLogResult(
                rs.getObject("uuid", UUID.class),
                rs.getString("actor"),
                rs.getString("action"),
                rs.getString("category"),
                rs.getString("target_user"),
                rs.getString("details"),
                rs.getString("ip_address"),
                rs.getTimestamp("timestamp").toInstant()
        );
    }
}