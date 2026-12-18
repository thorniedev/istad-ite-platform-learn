package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.dto.command.RegisterClientCommand;
import kh.edu.istad.platform.iam.application.dto.command.UpdateClientCommand;
import kh.edu.istad.platform.iam.application.dto.result.ClientDetailResult;
import kh.edu.istad.platform.iam.application.dto.result.ClientSummaryResult;
import kh.edu.istad.platform.iam.application.port.out.ClientManagementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class ClientManagementAdapter implements ClientManagementPort {

    private final JdbcTemplate jdbcTemplate;
    private final RegisteredClientRepository registeredClientRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<ClientSummaryResult> findAllClients() {
        String sql = "SELECT id, client_id, client_name, client_authentication_methods, authorization_grant_types, " +
                "redirect_uris, post_logout_redirect_uris, scopes, client_id_issued_at, client_settings FROM oauth2_registered_client " +
                "ORDER BY client_id_issued_at DESC";

        return jdbcTemplate.query(sql, this::mapRowToSummary);
    }

    @Override
    public Optional<ClientSummaryResult> findByClientId(String clientId) {
        String sql = "SELECT id, client_id, client_name, client_authentication_methods, authorization_grant_types, " +
                "redirect_uris, post_logout_redirect_uris, scopes, client_id_issued_at, client_settings FROM oauth2_registered_client " +
                "WHERE client_id = ?";

        List<ClientSummaryResult> results = jdbcTemplate.query(sql, this::mapRowToSummary, clientId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Optional<ClientDetailResult> findDetailByClientId(String clientId) {
        RegisteredClient rc = registeredClientRepository.findByClientId(clientId);
        if (rc == null) return Optional.empty();

        boolean isPublic = rc.getClientAuthenticationMethods().contains(ClientAuthenticationMethod.NONE);
        String clientType = isPublic ? "PUBLIC" : "CONFIDENTIAL";

        Set<String> grantTypes = new HashSet<>();
        rc.getAuthorizationGrantTypes().forEach(gt -> grantTypes.add(gt.getValue()));

        long accessTtlMinutes = rc.getTokenSettings().getAccessTokenTimeToLive().toMinutes();
        long refreshTtlDays = rc.getTokenSettings().getRefreshTokenTimeToLive().toDays();
        boolean reuseRefresh = rc.getTokenSettings().isReuseRefreshTokens();
        boolean requirePkce = rc.getClientSettings().isRequireProofKey();
        boolean requireConsent = rc.getClientSettings().isRequireAuthorizationConsent();

        String logoUrl = rc.getClientSettings().getSetting("logo_url");

        return Optional.of(new ClientDetailResult(
                rc.getId(),
                rc.getClientId(),
                rc.getClientName(),
                clientType,
                null,
                logoUrl != null ? logoUrl : "",
                grantTypes,
                rc.getRedirectUris(),
                rc.getPostLogoutRedirectUris(),
                rc.getScopes(),
                accessTtlMinutes > 0 ? accessTtlMinutes : 120,
                refreshTtlDays > 0 ? refreshTtlDays : 30,
                reuseRefresh,
                requirePkce,
                requireConsent,
                rc.getClientIdIssuedAt() != null ? rc.getClientIdIssuedAt() : Instant.now()
        ));
    }

    @Override
    @Transactional
    public void registerClient(RegisterClientCommand cmd) {
        boolean isPublic = "public".equalsIgnoreCase(cmd.clientType());

        RegisteredClient.Builder builder = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId(cmd.clientId())
                .clientName(cmd.clientName() != null ? cmd.clientName() : cmd.clientId())
                .clientIdIssuedAt(Instant.now());

        if (isPublic) {
            builder.clientAuthenticationMethod(ClientAuthenticationMethod.NONE);
        } else {
            builder.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC);
            builder.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST);
            String secret = (cmd.clientSecret() != null && !cmd.clientSecret().isBlank())
                    ? cmd.clientSecret()
                    : generateSecureSecret();
            builder.clientSecret(passwordEncoder.encode(secret));
        }

        if (cmd.grantTypes() != null && !cmd.grantTypes().isEmpty()) {
            cmd.grantTypes().forEach(gt -> builder.authorizationGrantType(new AuthorizationGrantType(gt.trim())));
        } else {
            builder.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE);
            builder.authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
        }

        if (cmd.redirectUris() != null) {
            cmd.redirectUris().forEach(builder::redirectUri);
        }
        if (cmd.postLogoutRedirectUris() != null) {
            cmd.postLogoutRedirectUris().forEach(builder::postLogoutRedirectUri);
        }
        if (cmd.scopes() != null && !cmd.scopes().isEmpty()) {
            cmd.scopes().forEach(builder::scope);
        } else {
            builder.scope("openid");
            builder.scope("profile");
            builder.scope("email");
        }

        var clientSettingsBuilder = ClientSettings.builder()
                .requireProofKey(isPublic)
                .requireAuthorizationConsent(cmd.requireConsent());

        if (cmd.logoUrl() != null && !cmd.logoUrl().isBlank()) {
            clientSettingsBuilder.setting("logo_url", cmd.logoUrl());
        }
        builder.clientSettings(clientSettingsBuilder.build());

        builder.tokenSettings(TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                .accessTokenTimeToLive(Duration.ofHours(2))
                .refreshTokenTimeToLive(Duration.ofDays(30))
                .reuseRefreshTokens(true)
                .build());

        registeredClientRepository.save(builder.build());
    }

    @Override
    @Transactional
    public void updateClient(UpdateClientCommand cmd) {
        RegisteredClient existing = registeredClientRepository.findByClientId(cmd.clientId());
        if (existing == null) {
            throw new IllegalArgumentException("Client not found: " + cmd.clientId());
        }

        RegisteredClient.Builder builder = RegisteredClient.from(existing)
                .clientName(cmd.clientName() != null ? cmd.clientName() : existing.getClientName());

        if (cmd.grantTypes() != null) {
            builder.authorizationGrantTypes(gts -> {
                gts.clear();
                cmd.grantTypes().forEach(gt -> gts.add(new AuthorizationGrantType(gt.trim())));
            });
        }

        if (cmd.redirectUris() != null) {
            builder.redirectUris(uris -> {
                uris.clear();
                uris.addAll(cmd.redirectUris());
            });
        }

        if (cmd.postLogoutRedirectUris() != null) {
            builder.postLogoutRedirectUris(uris -> {
                uris.clear();
                uris.addAll(cmd.postLogoutRedirectUris());
            });
        }

        if (cmd.scopes() != null) {
            builder.scopes(scopes -> {
                scopes.clear();
                scopes.addAll(cmd.scopes());
            });
        }

        var clientSettingsBuilder = ClientSettings.builder()
                .requireProofKey(cmd.requirePkce())
                .requireAuthorizationConsent(cmd.requireConsent());

        if (cmd.logoUrl() != null && !cmd.logoUrl().isBlank()) {
            clientSettingsBuilder.setting("logo_url", cmd.logoUrl());
        }
        builder.clientSettings(clientSettingsBuilder.build());

        Duration accessTtl = Duration.ofMinutes(cmd.accessTokenTtlMinutes() > 0 ? cmd.accessTokenTtlMinutes() : 120);
        Duration refreshTtl = Duration.ofDays(cmd.refreshTokenTtlDays() > 0 ? cmd.refreshTokenTtlDays() : 30);

        builder.tokenSettings(TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                .accessTokenTimeToLive(accessTtl)
                .refreshTokenTimeToLive(refreshTtl)
                .reuseRefreshTokens(cmd.reuseRefreshTokens())
                .build());

        registeredClientRepository.save(builder.build());
    }

    @Override
    @Transactional
    public String regenerateClientSecret(String clientId) {
        RegisteredClient existing = registeredClientRepository.findByClientId(clientId);
        if (existing == null) {
            throw new IllegalArgumentException("Client not found: " + clientId);
        }

        String rawSecret = generateSecureSecret();
        RegisteredClient updated = RegisteredClient.from(existing)
                .clientSecret(passwordEncoder.encode(rawSecret))
                .build();

        registeredClientRepository.save(updated);
        return rawSecret;
    }

    @Override
    @Transactional
    public void deleteClient(String clientId) {
        Optional<ClientSummaryResult> client = findByClientId(clientId);
        if (client.isPresent()) {
            String registeredId = client.get().id();
            jdbcTemplate.update("DELETE FROM oauth2_authorization WHERE registered_client_id = ?", registeredId);
            jdbcTemplate.update("DELETE FROM oauth2_authorization_consent WHERE registered_client_id = ?", registeredId);
            jdbcTemplate.update("DELETE FROM oauth2_registered_client WHERE client_id = ?", clientId);
        }
    }

    @Override
    public long countClients() {
        Long count = jdbcTemplate.queryForObject("SELECT count(*) FROM oauth2_registered_client", Long.class);
        return count != null ? count : 0;
    }

    private String generateSecureSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private ClientSummaryResult mapRowToSummary(ResultSet rs, int rowNum) throws SQLException {
        String authMethods = rs.getString("client_authentication_methods");
        String clientType = (authMethods != null && authMethods.contains("none")) ? "PUBLIC" : "CONFIDENTIAL";
        String clientSettings = rs.getString("client_settings");
        String logoUrl = extractLogoUrl(clientSettings);

        return new ClientSummaryResult(
                rs.getString("id"),
                rs.getString("client_id"),
                rs.getString("client_name"),
                clientType,
                logoUrl,
                StringUtils.commaDelimitedListToSet(rs.getString("authorization_grant_types")),
                StringUtils.commaDelimitedListToSet(rs.getString("redirect_uris")),
                StringUtils.commaDelimitedListToSet(rs.getString("post_logout_redirect_uris")),
                StringUtils.commaDelimitedListToSet(rs.getString("scopes")),
                rs.getTimestamp("client_id_issued_at") != null ? rs.getTimestamp("client_id_issued_at").toInstant() : Instant.now()
        );
    }

    private String extractLogoUrl(String clientSettings) {
        if (clientSettings == null || !clientSettings.contains("logo_url")) return "";
        try {
            Pattern p = Pattern.compile("\"logo_url\"\\s*:\\s*\"([^\"]+)\"");
            Matcher m = p.matcher(clientSettings);
            if (m.find()) {
                return m.group(1);
            }
        } catch (Exception ignored) {}
        return "";
    }
}