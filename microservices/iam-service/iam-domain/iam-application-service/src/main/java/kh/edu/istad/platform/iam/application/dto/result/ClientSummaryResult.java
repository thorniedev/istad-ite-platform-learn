package kh.edu.istad.platform.iam.application.dto.result;

import java.time.Instant;
import java.util.Set;

public record ClientSummaryResult(
        String id,
        String clientId,
        String clientName,
        String clientType,
        String logoUrl,
        Set<String> grantTypes,
        Set<String> redirectUris,
        Set<String> postLogoutRedirectUris,
        Set<String> scopes,
        Instant clientIdIssuedAt
) {}