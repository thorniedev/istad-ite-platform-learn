package kh.edu.istad.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.bootstrap.BootstrapContext;
import org.springframework.boot.bootstrap.BootstrapRegistry;
import org.springframework.boot.bootstrap.BootstrapRegistryInitializer;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.PlaceholdersResolver;
import org.springframework.boot.context.properties.bind.PropertySourcesPlaceholdersResolver;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.PropertiesPropertySourceLoader;
import org.springframework.boot.env.PropertySourceLoader;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.Profiles;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class OAuth2ConfigClientBootstrapInitializer implements BootstrapRegistryInitializer {

    private static final Logger log = LoggerFactory.getLogger(OAuth2ConfigClientBootstrapInitializer.class);

    private static final String CONFIG_OAUTH2_PREFIX = "spring.cloud.config.oauth2";
    private static final String SECURITY_OAUTH2_PREFIX = "spring.security.oauth2.client";
    private static final String ON_PROFILE_PROPERTY = "spring.config.activate.on-profile";

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration DEFAULT_READ_TIMEOUT = Duration.ofSeconds(10);
    private static final long DEFAULT_EXPIRES_IN_SECONDS = 300L;
    private static final long MAX_REFRESH_SKEW_SECONDS = 30L;

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
    };

    // private volatile String cachedToken;
    // private volatile Instant tokenExpiresAt = Instant.EPOCH;

    @Override
    public void initialize(BootstrapRegistry registry) {
        registry.registerIfAbsent(RestTemplate.class, this::createConfigRestTemplate);
    }

    private RestTemplate createConfigRestTemplate(BootstrapContext context) {
        Binder binder = resolveBinder(context);

        Duration connectTimeout = bindPositiveDuration(
                binder, CONFIG_OAUTH2_PREFIX + ".connect-timeout", DEFAULT_CONNECT_TIMEOUT);
        Duration readTimeout = bindPositiveDuration(
                binder, CONFIG_OAUTH2_PREFIX + ".read-timeout", DEFAULT_READ_TIMEOUT);

        String regId = binder.bind(CONFIG_OAUTH2_PREFIX + ".registration-id", String.class)
                .map(String::trim)
                .orElse("");

        if (regId.isEmpty()) {
            log.debug("No '{}.registration-id' configured; using default RestTemplate for Config Server",
                    CONFIG_OAUTH2_PREFIX);
            return new RestTemplate(createRequestFactory(connectTimeout, readTimeout));
        }

        String registrationPrefix = SECURITY_OAUTH2_PREFIX + ".registration." + regId;
        String providerId = binder.bind(registrationPrefix + ".provider", String.class)
                .map(String::trim)
                .orElse("");
        if (providerId.isEmpty()) {
            providerId = regId;
        }

        String tokenUri = requireNonBlank(binder,
                SECURITY_OAUTH2_PREFIX + ".provider." + providerId + ".token-uri",
                "OAuth2 token-uri for provider '" + providerId + "'");
        String clientId = requireNonBlank(binder,
                registrationPrefix + ".client-id",
                "OAuth2 client-id for registration '" + regId + "'");
        String clientSecret = requireNonBlank(binder,
                registrationPrefix + ".client-secret",
                "OAuth2 client-secret for registration '" + regId + "'");
        String scope = resolveScope(binder, registrationPrefix);

        log.info("OAuth2 Config Client enabled (registrationId={}, providerId={}, clientId={})",
                regId, providerId, clientId);

        RestTemplate tokenRestTemplate = new RestTemplate(createRequestFactory(connectTimeout, readTimeout));
        TokenClient tokenClient = new TokenClient(tokenRestTemplate, tokenUri, clientId, clientSecret, scope);

        RestTemplate configRestTemplate = new RestTemplate(createRequestFactory(connectTimeout, readTimeout));
        configRestTemplate.getInterceptors().add((request, body, execution) -> {
            String token = tokenClient.getAccessToken();
            request.getHeaders().setBearerAuth(token);

            ClientHttpResponse response = execution.execute(request, body);
            if (HttpStatus.UNAUTHORIZED.equals(response.getStatusCode())) {
                log.debug("Config Server returned 401; clearing cached OAuth2 token and retrying once");
                response.close();
                tokenClient.invalidate(token);
                request.getHeaders().setBearerAuth(tokenClient.getAccessToken());
                return execution.execute(request, body);
            }
            return response;
        });

        return configRestTemplate;
    }

    private Binder resolveBinder(BootstrapContext context) {
        if (context.isRegistered(Binder.class)) {
            Binder bootstrapBinder = context.get(Binder.class);
            if (bootstrapBinder != null
                    && bootstrapBinder.bind(CONFIG_OAUTH2_PREFIX + ".registration-id", String.class).isBound()) {
                return bootstrapBinder;
            }
        }
        return buildCompositeBinder();
    }
    private Binder buildCompositeBinder() {
        StandardEnvironment env = new StandardEnvironment();
        MutablePropertySources sources = new MutablePropertySources();
        env.getPropertySources().forEach(sources::addLast);

        List<PropertySource<?>> baseSources = loadConfigFiles(
                List.of("application.yaml", "application.yml", "application.properties"));

        List<String> activeProfiles = resolveActiveProfiles(env, baseSources);
        StandardEnvironment profileMatcher = new StandardEnvironment();
        if (!activeProfiles.isEmpty()) {
            profileMatcher.setActiveProfiles(activeProfiles.toArray(String[]::new));
            List<String> profileFiles = new ArrayList<>();
            for (String profile : activeProfiles) {
                profileFiles.add("application-" + profile + ".yaml");
                profileFiles.add("application-" + profile + ".yml");
                profileFiles.add("application-" + profile + ".properties");
            }
            for (PropertySource<?> ps : loadConfigFiles(profileFiles)) {
                if (matchesProfile(profileMatcher, ps)) {
                    sources.addLast(ps);
                }
            }
        }

        for (PropertySource<?> ps : baseSources) {
            if (matchesProfile(profileMatcher, ps)) {
                sources.addLast(ps);
            }
        }

        Iterable<ConfigurationPropertySource> configSources = ConfigurationPropertySources.from(sources);
        PlaceholdersResolver placeholdersResolver = new PropertySourcesPlaceholdersResolver(sources);
        return new Binder(configSources, placeholdersResolver);
    }

    private List<String> resolveActiveProfiles(StandardEnvironment env, List<PropertySource<?>> baseSources) {
        String[] envProfiles = env.getActiveProfiles();
        if (envProfiles.length > 0) {
            return List.of(envProfiles);
        }

        MutablePropertySources discoverySources = new MutablePropertySources();
        for (PropertySource<?> ps : baseSources) {
            if (ps.getProperty(ON_PROFILE_PROPERTY) == null) {
                discoverySources.addLast(ps);
            }
        }
        Binder discoveryBinder = new Binder(
                ConfigurationPropertySources.from(discoverySources),
                new PropertySourcesPlaceholdersResolver(discoverySources));

        return discoveryBinder.bind("spring.profiles.active", Bindable.listOf(String.class))
                .orElse(List.of())
                .stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private List<PropertySource<?>> loadConfigFiles(List<String> fileNames) {
        YamlPropertySourceLoader yamlLoader = new YamlPropertySourceLoader();
        PropertiesPropertySourceLoader propertiesLoader = new PropertiesPropertySourceLoader();
        List<PropertySource<?>> result = new ArrayList<>();

        for (String fileName : fileNames) {
            Resource resource = new ClassPathResource(fileName);
            if (!resource.exists()) {
                continue;
            }
            PropertySourceLoader loader = fileName.endsWith(".properties") ? propertiesLoader : yamlLoader;
            try {
                result.addAll(loader.load(fileName, resource));
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to load " + fileName + " during Config Client bootstrap", ex);
            }
        }
        return result;
    }

    private static boolean matchesProfile(StandardEnvironment matcher, PropertySource<?> propertySource) {
        Object expression = propertySource.getProperty(ON_PROFILE_PROPERTY);
        if (expression == null) {
            return true;
        }
        String text = expression.toString().trim();
        return text.isEmpty() || matcher.acceptsProfiles(Profiles.of(text));
    }

    private static String resolveScope(Binder binder, String registrationPrefix) {
        List<String> configScopes = binder.bind(CONFIG_OAUTH2_PREFIX + ".scope", Bindable.listOf(String.class))
                .orElse(List.of());
        List<String> effective = configScopes.isEmpty()
                ? binder.bind(registrationPrefix + ".scope", Bindable.listOf(String.class)).orElse(List.of())
                : configScopes;

        return effective.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .reduce((a, b) -> a + " " + b)
                .orElse("");
    }

    private static String requireNonBlank(Binder binder, String propertyName, String description) {
        String value = binder.bind(propertyName, String.class)
                .map(String::trim)
                .orElse("");
        if (value.isEmpty()) {
            throw new IllegalStateException(
                    "Missing required " + description + " (property: " + propertyName + ")");
        }
        return value;
    }

    private static Duration bindPositiveDuration(Binder binder, String propertyName, Duration defaultValue) {
        Duration value = binder.bind(propertyName, Duration.class).orElse(defaultValue);
        if (value.isNegative() || value.isZero()) {
            throw new IllegalStateException(
                    "Property '" + propertyName + "' must be positive, got: " + value);
        }
        return value;
    }

    private static ClientHttpRequestFactory createRequestFactory(Duration connectTimeout, Duration readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return factory;
    }

    private record CachedToken(String value, Instant refreshAt) {
    }

    private static final class TokenClient {
        private final RestTemplate restTemplate;
        private final String tokenUri;
        private final String clientId;
        private final String clientSecret;
        private final String scope;

        private volatile CachedToken cachedToken;

        private TokenClient(
                RestTemplate restTemplate,
                String tokenUri,
                String clientId,
                String clientSecret,
                String scope) {
            this.restTemplate = restTemplate;
            this.tokenUri = tokenUri;
            this.clientId = clientId;
            this.clientSecret = clientSecret;
            this.scope = scope;
        }

        private String getAccessToken() {
            CachedToken current = this.cachedToken;
            if (current != null && Instant.now().isBefore(current.refreshAt())) {
                return current.value();
            }

            synchronized (this) {
                current = this.cachedToken;
                if (current != null && Instant.now().isBefore(current.refreshAt())) {
                    return current.value();
                }
                CachedToken fetched = fetchToken();
                this.cachedToken = fetched;
                return fetched.value();
            }
        }

        private synchronized void invalidate(String failedToken) {
            if (this.cachedToken != null && this.cachedToken.value().equals(failedToken)) {
                this.cachedToken = null;
            }
        }

        private CachedToken fetchToken() {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.setBasicAuth(clientId, clientSecret);

            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "client_credentials");
            if (!scope.isEmpty()) {
                form.add("scope", scope);
            }

            try {
                ResponseEntity<Map<String, Object>> entity = restTemplate.exchange(
                        tokenUri,
                        HttpMethod.POST,
                        new HttpEntity<>(form, headers),
                        MAP_TYPE);

                Map<String, Object> body = entity.getBody();
                if (body == null) {
                    throw new IllegalStateException("Empty OAuth2 token response from " + tokenUri);
                }

                Object rawToken = body.get("access_token");
                if (!(rawToken instanceof String accessToken) || accessToken.isBlank()) {
                    throw new IllegalStateException("Missing or blank 'access_token' from " + tokenUri);
                }

                long expiresInSeconds = parseExpiresIn(body.get("expires_in"));
                long skewSeconds = Math.min(MAX_REFRESH_SKEW_SECONDS, Math.max(1L, expiresInSeconds / 10));
                Instant refreshAt = Instant.now().plusSeconds(Math.max(1L, expiresInSeconds - skewSeconds));

                log.debug("Fetched OAuth2 token for Config Server from {} (expiresIn={}s)",
                        tokenUri, expiresInSeconds);
                return new CachedToken(accessToken, refreshAt);
            } catch (HttpStatusCodeException ex) {
                throw new IllegalStateException(
                        "OAuth2 token request to " + tokenUri + " failed with HTTP " + ex.getStatusCode(), ex);
            } catch (RestClientException ex) {
                throw new IllegalStateException(
                        "OAuth2 token request to " + tokenUri + " failed: " + ex.getMessage(), ex);
            }
        }

        private static long parseExpiresIn(Object rawExpiresIn) {
            if (rawExpiresIn instanceof Number number) {
                long value = number.longValue();
                return value > 0 ? value : DEFAULT_EXPIRES_IN_SECONDS;
            }
            if (rawExpiresIn instanceof String text) {
                try {
                    long value = Long.parseLong(text.trim());
                    return value > 0 ? value : DEFAULT_EXPIRES_IN_SECONDS;
                } catch (NumberFormatException ignored) {
                    return DEFAULT_EXPIRES_IN_SECONDS;
                }
            }
            return DEFAULT_EXPIRES_IN_SECONDS;
        }
    }

}