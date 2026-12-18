package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.port.out.OAuthTokenRevocationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class JdbcOAuthTokenRevocationAdapter implements OAuthTokenRevocationPort {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void revokeAllByPrincipal(String principalName) {
        int deleted = jdbcTemplate.update(
                "DELETE FROM oauth2_authorization WHERE principal_name = ?",
                principalName
        );
        log.info("Revoked {} OAuth2 authorization/token record(s) for principal {}", deleted, principalName);
    }
}