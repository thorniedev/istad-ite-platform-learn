package kh.edu.istad.platform.iam.persistence.adapter;

import kh.edu.istad.platform.iam.application.port.out.SecurityPolicyRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.SecurityPolicy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityPolicyPersistenceAdapter implements SecurityPolicyRepositoryPort {

    private final JdbcTemplate jdbcTemplate;
    private final AtomicReference<SecurityPolicy> cache = new AtomicReference<>();

    @Override
    // @Transactional(readOnly = true)
    public SecurityPolicy getPolicy() {
        if (cache.get() != null) {
            return cache.get();
        }

        try {
            String sql = """
                SELECT min_password_length, require_uppercase, require_lowercase, require_numbers,
                       require_special_chars, max_failed_attempts, lockout_duration_minutes, password_expiry_days
                FROM system_security_settings WHERE id = 1
            """;
            List<SecurityPolicy> results = jdbcTemplate.query(sql, (rs, rowNum) -> SecurityPolicy.builder()
                    .minPasswordLength(rs.getInt("min_password_length"))
                    .requireUppercase(rs.getBoolean("require_uppercase"))
                    .requireLowercase(rs.getBoolean("require_lowercase"))
                    .requireNumbers(rs.getBoolean("require_numbers"))
                    .requireSpecialChars(rs.getBoolean("require_special_chars"))
                    .maxFailedAttempts(rs.getInt("max_failed_attempts"))
                    .lockoutDurationMinutes(rs.getInt("lockout_duration_minutes"))
                    .passwordExpiryDays(rs.getInt("password_expiry_days"))
                    .build()
            );
            if (!results.isEmpty()) {
                cache.set(results.get(0));
            } else {
                SecurityPolicy defaultPolicy = SecurityPolicy.defaultPolicy();
                savePolicy(defaultPolicy, "SYSTEM");
                cache.set(defaultPolicy);
            }
        } catch (Exception ex) {
            log.warn("Could not query security settings, using fallback default: {}", ex.getMessage());
            cache.set(SecurityPolicy.defaultPolicy());
        }

        return cache.get();
    }

    @Override
    @Transactional
    public SecurityPolicy savePolicy(SecurityPolicy policy, String updatedBy) {
        String sql = """
            INSERT INTO system_security_settings 
            (id, min_password_length, require_uppercase, require_lowercase, require_numbers, require_special_chars, max_failed_attempts, lockout_duration_minutes, password_expiry_days, updated_by, updated_at)
            VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            ON CONFLICT (id) DO UPDATE SET
                min_password_length = EXCLUDED.min_password_length,
                require_uppercase = EXCLUDED.require_uppercase,
                require_lowercase = EXCLUDED.require_lowercase,
                require_numbers = EXCLUDED.require_numbers,
                require_special_chars = EXCLUDED.require_special_chars,
                max_failed_attempts = EXCLUDED.max_failed_attempts,
                lockout_duration_minutes = EXCLUDED.lockout_duration_minutes,
                password_expiry_days = EXCLUDED.password_expiry_days,
                updated_by = EXCLUDED.updated_by,
                updated_at = CURRENT_TIMESTAMP
        """;
        jdbcTemplate.update(sql,
                policy.getMinPasswordLength(),
                policy.isRequireUppercase(),
                policy.isRequireLowercase(),
                policy.isRequireNumbers(),
                policy.isRequireSpecialChars(),
                policy.getMaxFailedAttempts(),
                policy.getLockoutDurationMinutes(),
                policy.getPasswordExpiryDays(),
                updatedBy != null ? updatedBy : "SYSTEM"
        );
        cache.set(policy);
        return policy;
    }

//    private void ensureTableExists() {
//        String ddl = """
//            CREATE TABLE IF NOT EXISTS system_security_settings (
//                id INT PRIMARY KEY DEFAULT 1,
//                min_password_length INT NOT NULL DEFAULT 8,
//                require_uppercase BOOLEAN NOT NULL DEFAULT true,
//                require_lowercase BOOLEAN NOT NULL DEFAULT true,
//                require_numbers BOOLEAN NOT NULL DEFAULT true,
//                require_special_chars BOOLEAN NOT NULL DEFAULT true,
//                max_failed_attempts INT NOT NULL DEFAULT 5,
//                lockout_duration_minutes INT NOT NULL DEFAULT 15,
//                password_expiry_days INT NOT NULL DEFAULT 90,
//                updated_by VARCHAR(100) DEFAULT 'SYSTEM',
//                updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
//            );
//        """;
//        jdbcTemplate.execute(ddl);
//    }
}