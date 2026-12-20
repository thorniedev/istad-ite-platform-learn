package kh.edu.istad.platform.iam.restapi.dto;

import java.time.Instant;
import java.util.Set;

public record ClientResponse(
        String id,
        String clientId,
        String clientName,
        String clientType,
        String logoUrl,
        Set<String> grantTypes,
        Set<String> redirectUris,
        String redirectUri,
        Set<String> postLogoutRedirectUris,
        Set<String> scopes,
        Instant issuedAt
) {}