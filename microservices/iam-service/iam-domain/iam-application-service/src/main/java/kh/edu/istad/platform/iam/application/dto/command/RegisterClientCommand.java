package kh.edu.istad.platform.iam.application.dto.command;

import java.util.Set;

public record RegisterClientCommand(
        String clientId,
        String clientName,
        String clientSecret,
        String clientType,
        String logoUrl,
        Set<String> grantTypes,
        Set<String> redirectUris,
        Set<String> postLogoutRedirectUris,
        Set<String> scopes,
        boolean requireConsent
) {}