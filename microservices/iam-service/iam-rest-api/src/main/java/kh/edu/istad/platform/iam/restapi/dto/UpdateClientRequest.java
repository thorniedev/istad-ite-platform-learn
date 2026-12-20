package kh.edu.istad.platform.iam.restapi.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record UpdateClientRequest(
        @NotBlank String clientName,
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