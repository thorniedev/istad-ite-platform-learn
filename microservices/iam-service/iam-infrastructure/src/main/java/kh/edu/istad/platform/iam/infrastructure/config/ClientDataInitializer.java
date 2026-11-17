package kh.edu.istad.platform.iam.infrastructure.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class ClientDataInitializer {

    private final RegisteredClientRepository registeredClientRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        // Seeded admin client with "client.create" scope for RFC 7591 Dynamic Registration
        if (registeredClientRepository.findByClientId("admin-client") == null) {
            RegisteredClient adminClient = RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("admin-client")
                    .clientName("Admin Client for Dynamic Registration")
                    .clientSecret(passwordEncoder.encode("admin-secret"))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .scope("client.create")
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenTimeToLive(Duration.ofHours(2))
                            .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                            .build())
                    .build();
            registeredClientRepository.save(adminClient);
        }

        // Pre-seeded front-bff-client for Gateway
//        if (registeredClientRepository.findByClientId("front-bff-client") == null) {
//            RegisteredClient frontBffClient = RegisteredClient.withId(UUID.randomUUID().toString())
//                    .clientId("front-bff-client")
//                    .clientName("Gateway Front BFF Client")
//                    .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
//                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
//                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
//                    .redirectUri("http://localhost:9999/login/oauth2/code/front-bff-client")
//                    .postLogoutRedirectUri("http://localhost:9999/")
//                    .scope(OidcScopes.OPENID)
//                    .scope(OidcScopes.PROFILE)
//                    .clientSettings(ClientSettings.builder()
//                            .requireProofKey(true)
//                            .requireAuthorizationConsent(false)
//                            .build())
//                    .tokenSettings(TokenSettings.builder()
//                            .accessTokenTimeToLive(Duration.ofHours(5))
//                            .refreshTokenTimeToLive(Duration.ofDays(7))
//                            .reuseRefreshTokens(false)
//                            .build())
//                    .build();
//            registeredClientRepository.save(frontBffClient);
//        }
    }
}