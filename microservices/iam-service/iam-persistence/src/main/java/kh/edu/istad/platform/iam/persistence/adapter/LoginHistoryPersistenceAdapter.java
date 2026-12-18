package kh.edu.istad.platform.iam.persistence.adapter;

import kh.edu.istad.platform.iam.application.dto.result.LoginHistoryResult;
import kh.edu.istad.platform.iam.application.port.out.LoginHistoryRepositoryPort;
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
public class LoginHistoryPersistenceAdapter implements LoginHistoryRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void recordLogin(String username, String ip, String userAgent, String browser, String os, String location, boolean success, String reason) {
        String sql = "INSERT INTO login_history (uuid, username, ip_address, user_agent, browser, os, location, success, failure_reason, timestamp) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        jdbcTemplate.update(sql, UUID.randomUUID(), username, ip, userAgent, browser, os, location, success, reason);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginHistoryResult> findByUsername(String username) {
        String sql = "SELECT uuid, username, ip_address, browser, os, location, success, failure_reason, timestamp " +
                "FROM login_history WHERE username = ? ORDER BY timestamp DESC LIMIT 50";
        return jdbcTemplate.query(sql, this::mapRow, username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginHistoryResult> findRecentAll() {
        String sql = "SELECT uuid, username, ip_address, browser, os, location, success, failure_reason, timestamp " +
                "FROM login_history ORDER BY timestamp DESC LIMIT 100";
        return jdbcTemplate.query(sql, this::mapRow);
    }

    private LoginHistoryResult mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new LoginHistoryResult(
                rs.getObject("uuid", UUID.class),
                rs.getString("username"),
                rs.getString("ip_address"),
                rs.getString("browser"),
                rs.getString("os"),
                rs.getString("location"),
                rs.getBoolean("success"),
                rs.getString("failure_reason"),
                rs.getTimestamp("timestamp").toInstant()
        );
    }
}