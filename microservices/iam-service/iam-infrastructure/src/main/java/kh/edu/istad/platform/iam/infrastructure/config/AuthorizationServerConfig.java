package kh.edu.istad.platform.iam.infrastructure.config;

import com.nimbusds.jose.jwk.JWK;
import kh.edu.istad.platform.iam.infrastructure.security.TwoFactorAuthenticationSuccessHandler;
import org.springframework.beans.factory.annotation.Value;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import kh.edu.istad.platform.iam.infrastructure.social.FederatedAuthenticationSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.oidc.OidcClientRegistration;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcClientRegistrationAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcClientRegistrationAuthenticationValidator;
import org.springframework.security.oauth2.server.authorization.oidc.converter.OidcClientRegistrationRegisteredClientConverter;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import jakarta.servlet.DispatcherType;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;

@Configuration
@RequiredArgsConstructor
public class AuthorizationServerConfig {

    private final FederatedAuthenticationSuccessHandler federatedSuccessHandler;
    private final TwoFactorAuthenticationSuccessHandler twoFactorSuccessHandler;

    @Value("${spring.security.oauth2.authorizationserver.issuer:http://localhost:9000}")
    private String issuerUri;

    @Value("${app.oauth2.jwk.key-id:}")
    private String configuredKeyId;

    @Value("${app.oauth2.jwk.public-key:}")
    private String configuredPublicKey;

    @Value("${app.oauth2.jwk.private-key:}")
    private String configuredPrivateKey;

    private volatile JWKSet cachedJwkSet;

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = new OAuth2AuthorizationServerConfigurer();
        http
                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
                .with(authorizationServerConfigurer, authorizationServer ->
                        authorizationServer
                                .oidc(oidc -> oidc
                                        //.clientRegistrationEndpoint(Customizer.withDefaults())
                                        .clientRegistrationEndpoint(clientRegistration -> clientRegistration
                                                .authenticationProviders(configureClientRegistrationProviders())
                                        )
                                )
                )
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                        )
                );
        return http.build();
    }

    private Consumer<List<AuthenticationProvider>> configureClientRegistrationProviders() {
        return providers -> {
            for (AuthenticationProvider provider : providers) {
                if (provider instanceof OidcClientRegistrationAuthenticationProvider oidcRegistrationProvider) {
                    // 1. Allow 'scope' in dynamic client registration via SIMPLE_SCOPE_VALIDATOR
                    oidcRegistrationProvider.setAuthenticationValidator(
                            OidcClientRegistrationAuthenticationValidator.DEFAULT_REDIRECT_URI_VALIDATOR
                                    .andThen(OidcClientRegistrationAuthenticationValidator.DEFAULT_POST_LOGOUT_REDIRECT_URI_VALIDATOR)
                                    .andThen(OidcClientRegistrationAuthenticationValidator.DEFAULT_JWK_SET_URI_VALIDATOR)
                                    .andThen(OidcClientRegistrationAuthenticationValidator.SIMPLE_SCOPE_VALIDATOR)
                    );
                    // 2. Properly handle 'token_endpoint_auth_method: none' for public PKCE clients
                    Converter<OidcClientRegistration, RegisteredClient> defaultConverter =
                            new OidcClientRegistrationRegisteredClientConverter();
                    oidcRegistrationProvider.setRegisteredClientConverter(clientRegistration -> {
                        RegisteredClient registeredClient = defaultConverter.convert(clientRegistration);
                        var builder = RegisteredClient.from(registeredClient);
                        if ("none".equals(clientRegistration.getTokenEndpointAuthenticationMethod())) {
                            builder.clientAuthenticationMethod(ClientAuthenticationMethod.NONE);
                            builder.clientSecret(null);
                        }
                        if (registeredClient.getScopes().isEmpty()) {
                            builder.scope(OidcScopes.OPENID).scope(OidcScopes.PROFILE);
                        }
                        builder.postLogoutRedirectUri("http://localhost:9999");
                        builder.postLogoutRedirectUri("http://localhost:9999/");
                        builder.clientSettings(ClientSettings.builder()
                                .requireProofKey(true)
                                .requireAuthorizationConsent(false)
                                .build());
                        return builder.build();
                    });
                }
            }
        };
    }

    @Bean
    @Order(2)
    public SecurityFilterChain standardSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/connect/register",
                        "/api/**",
                        "/login",
                        "/register",
                        "/verify-email",
                        "/verify-2fa",
                        "/login/oauth2/**",
                        "/auth/telegram/**",
                        "/forgot-password",
                        "/logout"
                ))
                .authorizeHttpRequests(authorize -> authorize
                        // Permit internal SPA forwarding and error dispatches
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/scalar/**"
                        ).permitAll()
                        .requestMatchers(
                                "/login",
                                "/register",
                                "/verify-email",
                                "/verify-2fa",
                                "/.well-known/appspecific/**",
                                "/auth/telegram/**",
                                "/api/v1/auth/**",
                                "/api/auth/**",
                                "/forgot-password",
                                "/index.html",
                                "/assets/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico",
                                "/*.svg",
                                "/*.png"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .requestCache(cache -> {
                    HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
                    requestCache.setRequestMatcher(new NegatedRequestMatcher(new OrRequestMatcher(
                            PathPatternRequestMatcher.pathPattern("/.well-known/**"),
                            PathPatternRequestMatcher.pathPattern("/favicon.ico"),
                            PathPatternRequestMatcher.pathPattern("/api/**"),
                            PathPatternRequestMatcher.pathPattern("/assets/**"),
                            PathPatternRequestMatcher.pathPattern("/error")
                    )));
                    cache.requestCache(requestCache);
                })
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(twoFactorSuccessHandler)
                        .failureHandler((request, response, exception) -> {
                            if (exception instanceof org.springframework.security.authentication.LockedException) {
                                response.sendRedirect("/login?error=locked");
                            } else if (exception instanceof org.springframework.security.authentication.DisabledException) {
                                String username = request.getParameter("username");
                                String redirectUrl = "/login?error=unverified";
                                if (username != null && !username.isBlank()) {
                                    redirectUrl += "&username=" + java.net.URLEncoder.encode(username, java.nio.charset.StandardCharsets.UTF_8);
                                }
                                response.sendRedirect(redirectUrl);
                            } else {
                                response.sendRedirect("/login?error=true");
                            }
                        })
                        .permitAll()
                )
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .successHandler(federatedSuccessHandler)
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(PathPatternRequestMatcher.pathPattern("/logout"))
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // Section E.1: JDBC Components
    @Bean
    public RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }

    @Bean
    public OAuth2AuthorizationService authorizationService(
            JdbcTemplate jdbcTemplate,
            RegisteredClientRepository registeredClientRepository
    ) {
        JdbcOAuth2AuthorizationService authorizationService =
                new JdbcOAuth2AuthorizationService(jdbcTemplate, registeredClientRepository);

        // Allow application domain classes and standard Java types in Jackson 3 polymorphic type validator
        tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator.Builder typeValidatorBuilder =
                tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator.builder()
                        .allowIfSubType("kh.edu.istad.platform.iam")
                        .allowIfSubType("java.lang")
                        .allowIfSubType("java.util")
                        .allowIfSubType("java.time");

        List<tools.jackson.databind.JacksonModule> modules =
                org.springframework.security.jackson.SecurityJacksonModules.getModules(
                        AuthorizationServerConfig.class.getClassLoader(),
                        typeValidatorBuilder
                );

        tools.jackson.databind.json.JsonMapper jsonMapper =
                tools.jackson.databind.json.JsonMapper.builder()
                        .addModules(modules)
                        .build();

        var rowMapper = new JdbcOAuth2AuthorizationService.JsonMapperOAuth2AuthorizationRowMapper(
                registeredClientRepository, jsonMapper
        );
        var paramsMapper = new JdbcOAuth2AuthorizationService.JsonMapperOAuth2AuthorizationParametersMapper(jsonMapper);

        authorizationService.setAuthorizationRowMapper(rowMapper);
        authorizationService.setAuthorizationParametersMapper(paramsMapper);

        return authorizationService;
    }

//    @Bean
//    public OAuth2AuthorizationService authorizationService(
//            JdbcTemplate jdbcTemplate,
//            RegisteredClientRepository registeredClientRepository
//    ) {
//        return new JdbcOAuth2AuthorizationService(jdbcTemplate, registeredClientRepository);
//    }

    @Bean
    public OAuth2AuthorizationConsentService authorizationConsentService(
            JdbcTemplate jdbcTemplate,
            RegisteredClientRepository registeredClientRepository
    ) {
        return new JdbcOAuth2AuthorizationConsentService(jdbcTemplate, registeredClientRepository);
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .issuer(issuerUri)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Persistent RSA JWK Key Source (Env override -> PostgreSQL persistence -> Auto-generate once)
    @Bean
    public JWKSource<SecurityContext> jwkSource(JdbcTemplate jdbcTemplate) {
        return (jwkSelector, securityContext) -> jwkSelector.select(getOrLoadJwkSet(jdbcTemplate));
    }

    // RSA JWK Key Source for signing tokens
//    @Bean
//    public JWKSource<SecurityContext> jwkSource() {
//        KeyPair keyPair = generateRsaKey();
//        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
//        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
//        RSAKey rsaKey = new RSAKey.Builder(publicKey)
//                .privateKey(privateKey)
//                .keyID(UUID.randomUUID().toString())
//                .build();
//        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
//    }

    private JWKSet getOrLoadJwkSet(JdbcTemplate jdbcTemplate) {
        if (cachedJwkSet != null) {
            return cachedJwkSet;
        }
        synchronized (this) {
            if (cachedJwkSet != null) {
                return cachedJwkSet;
            }

            // 1. Optional Production Override via Environment Variables (Base64 X.509 & PKCS#8)
            if (configuredPublicKey != null && !configuredPublicKey.isBlank()
                    && configuredPrivateKey != null && !configuredPrivateKey.isBlank()) {
                String kid = (configuredKeyId != null && !configuredKeyId.isBlank())
                        ? configuredKeyId
                        : "env-rsa-key-1";
                RSAKey envKey = buildRsaKey(kid, configuredPublicKey, configuredPrivateKey);
                cachedJwkSet = new JWKSet(envKey);
                return cachedJwkSet;
            }

            // 2. Load active keys from PostgreSQL (after Liquibase has initialized)
            List<JWK> keys = loadActiveKeysFromDb(jdbcTemplate);

            // 3. First-time bootstrap: generate once and persist to PostgreSQL
            if (keys.isEmpty()) {
                KeyPair keyPair = generateRsaKey();
                String kid = UUID.randomUUID().toString();
                String pubBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
                String privBase64 = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

                jdbcTemplate.update(
                        """
                        INSERT INTO oauth2_jwk_keys (id, public_key, private_key, algorithm, active)
                        VALUES (?, ?, ?, 'RS256', TRUE)
                        ON CONFLICT (id) DO NOTHING
                        """,
                        kid, pubBase64, privBase64
                );

                keys = loadActiveKeysFromDb(jdbcTemplate);
            }

            cachedJwkSet = new JWKSet(keys);
            return cachedJwkSet;
        }
    }

    private List<JWK> loadActiveKeysFromDb(JdbcTemplate jdbcTemplate) {
        String sql = "SELECT id, public_key, private_key FROM oauth2_jwk_keys WHERE active = TRUE ORDER BY created_at DESC";
        return new ArrayList<>(jdbcTemplate.query(sql, (rs, rowNum) ->
                buildRsaKey(
                        rs.getString("id"),
                        rs.getString("public_key"),
                        rs.getString("private_key")
                )
        ));
    }

    private static RSAKey buildRsaKey(String kid, String publicKeyBase64, String privateKeyBase64) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            byte[] publicBytes = Base64.getDecoder().decode(stripPemHeaders(publicKeyBase64));
            RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(publicBytes));

            byte[] privateBytes = Base64.getDecoder().decode(stripPemHeaders(privateKeyBase64));
            RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateBytes));

            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(kid)
                    .build();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to load RSA JWK key: " + kid, ex);
        }
    }

    private static String stripPemHeaders(String key) {
        return key
                .replaceAll("-----BEGIN [A-Z ]+-----", "")
                .replaceAll("-----END [A-Z ]+-----", "")
                .replaceAll("\\s+", "");
    }

    private static KeyPair generateRsaKey() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            return keyPairGenerator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}