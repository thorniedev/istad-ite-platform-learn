package kh.edu.istad.platform.iam.restapi.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record RegisterClientRequest(
        @NotBlank String clientId,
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