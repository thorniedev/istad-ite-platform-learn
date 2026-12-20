package kh.edu.istad.platform.iam.application.dto.command;

import java.util.Set;

public record UpdateClientCommand(
        String clientId,
        String clientName,
        String logoUrl,
        Set<String> grantTypes,
        Set<String> redirectUris,
        Set<String> postLogoutRedirectUris,
        Set<String> scopes,
        long accessTokenTtlMinutes,
        long refreshTokenTtlDays,
        boolean reuseRefreshTokens,
        boolean requirePkce,
        boolean requireConsent
) {}