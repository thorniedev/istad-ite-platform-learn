package kh.edu.istad.platform.iam.application.dto.result;

import java.time.Instant;
import java.util.Set;

public record ClientDetailResult(
        String id,
        String clientId,
        String clientName,
        String clientType,
        String clientSecret,
        String logoUrl,
        Set<String> grantTypes,
        Set<String> redirectUris,
        Set<String> postLogoutRedirectUris,
        Set<String> scopes,
        long accessTokenTtlMinutes,
        long refreshTokenTtlDays,
        boolean reuseRefreshTokens,
        boolean requirePkce,
        boolean requireConsent,
        Instant clientIdIssuedAt
) {}