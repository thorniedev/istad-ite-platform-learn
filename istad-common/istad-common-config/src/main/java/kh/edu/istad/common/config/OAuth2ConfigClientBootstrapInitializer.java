package kh.edu.istad.common.config;

import org.springframework.boot.bootstrap.BootstrapRegistry;
import org.springframework.boot.bootstrap.BootstrapRegistryInitializer;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.PlaceholdersResolver;
import org.springframework.boot.context.properties.bind.PropertySourcesPlaceholdersResolver;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class OAuth2ConfigClientBootstrapInitializer implements BootstrapRegistryInitializer {

    private volatile String cachedToken;
    private volatile Instant tokenExpiresAt = Instant.EPOCH;

    @Override
    public void initialize(BootstrapRegistry registry) {
        registry.register(RestTemplate.class, context -> {
            Binder binder = buildCompositeBinder();

            String regId = binder.bind("spring.cloud.config.oauth2.registration-id", String.class)
                    .orElse("");

            if (regId.isBlank()) {
                System.out.println(">>> [istad-common-config] No 'spring.cloud.config.oauth2.registration-id' found. Using default RestTemplate.");
                return new RestTemplate();
            }

            String basePrefix = "spring.security.oauth2.client";
            String tokenUri = binder.bind(basePrefix + ".provider." + regId + ".token-uri", String.class)
                    .orElse("http://localhost:9000/oauth2/token");
            String clientId = binder.bind(basePrefix + ".registration." + regId + ".client-id", String.class)
                    .orElseThrow(() -> new IllegalStateException("Missing OAuth2 client-id for: " + regId));
            String clientSecret = binder.bind(basePrefix + ".registration." + regId + ".client-secret", String.class)
                    .orElseThrow(() -> new IllegalStateException("Missing OAuth2 client-secret for: " + regId));

            System.out.println(">>> [istad-common-config] OAuth2 Config Client active (registration-id=" + regId + ", client-id=" + clientId + ")");

            RestTemplate tokenRestTemplate = new RestTemplate();
            RestTemplate configRestTemplate = new RestTemplate();

            configRestTemplate.getInterceptors().add((request, body, execution) -> {
                String token = getAccessToken(tokenRestTemplate, tokenUri, clientId, clientSecret);
                request.getHeaders().setBearerAuth(token);
                return execution.execute(request, body);
            });

            return configRestTemplate;
        });
    }

    private Binder buildCompositeBinder() {
        MutablePropertySources sources = new MutablePropertySources();
        StandardEnvironment env = new StandardEnvironment();
        env.getPropertySources().forEach(sources::addLast);

        YamlPropertySourceLoader yamlLoader = new YamlPropertySourceLoader();
        for (String fileName : List.of("application.yaml", "application.yml")) {
            Resource resource = new ClassPathResource(fileName);
            if (resource.exists()) {
                try {
                    List<PropertySource<?>> loaded = yamlLoader.load(fileName, resource);
                    for (PropertySource<?> ps : loaded) {
                        sources.addLast(ps);
                    }
                } catch (IOException ex) {
                    throw new IllegalStateException("Failed to load " + fileName + " in OAuth2ConfigClientBootstrapInitializer", ex);
                }
            }
        }

        Iterable<ConfigurationPropertySource> configSources = ConfigurationPropertySources.from(sources);
        PlaceholdersResolver placeholdersResolver = new PropertySourcesPlaceholdersResolver(sources);
        return new Binder(configSources, placeholdersResolver);
    }

    private synchronized String getAccessToken(
            RestTemplate restTemplate, String tokenUri, String clientId, String clientSecret) {
        if (cachedToken != null && Instant.now().isBefore(tokenExpiresAt.minusSeconds(30))) {
            return cachedToken;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(clientId, clientSecret);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("scope", "config.read");

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    tokenUri, new HttpEntity<>(form, headers), Map.class);

            if (response == null || !response.containsKey("access_token")) {
                throw new IllegalStateException("Failed to obtain OAuth2 token from " + tokenUri);
            }

            this.cachedToken = (String) response.get("access_token");
            long expiresIn = ((Number) response.getOrDefault("expires_in", 300)).longValue();
            this.tokenExpiresAt = Instant.now().plusSeconds(expiresIn);
            System.out.println(">>> [istad-common-config] Successfully fetched JWT token from " + tokenUri);
            return this.cachedToken;
        } catch (HttpStatusCodeException ex) {
            throw new IllegalStateException(
                    "OAuth2 token request to " + tokenUri + " failed with " + ex.getStatusCode() + ": " + ex.getResponseBodyAsString(), ex);
        }
    }
}

//package kh.edu.istad.common.config;
//
//import org.springframework.boot.bootstrap.BootstrapRegistry;
//import org.springframework.boot.bootstrap.BootstrapRegistryInitializer;
//import org.springframework.boot.context.properties.bind.Binder;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.client.RestTemplate;
//
//import java.time.Instant;
//import java.util.Map;
//
//public class OAuth2ConfigClientBootstrapInitializer implements BootstrapRegistryInitializer {
//
//    private volatile String cachedToken;
//    private volatile Instant tokenExpiresAt = Instant.EPOCH;
//
//    @Override
//    public void initialize(BootstrapRegistry registry) {
//        registry.register(RestTemplate.class, context -> {
//            Binder binder = context.get(Binder.class);
//
//            String regId = binder.bind("spring.cloud.config.oauth2.registration-id", String.class)
//                    .orElse("");
//
//            // ប្រសិនបើ Service ណាមួយមិនបានកំណត់ registration-id ទេ ឱ្យប្រើ RestTemplate ធម្មតា
//            if (regId.isBlank()) {
//                return new RestTemplate();
//            }
//
//            String basePrefix = "spring.security.oauth2.client";
//            String tokenUri = binder.bind(basePrefix + ".provider." + regId + ".token-uri", String.class)
//                    .orElse("http://localhost:9000/oauth2/token");
//            String clientId = binder.bind(basePrefix + ".registration." + regId + ".client-id", String.class)
//                    .orElseThrow(() -> new IllegalStateException("Missing OAuth2 client-id for: " + regId));
//            String clientSecret = binder.bind(basePrefix + ".registration." + regId + ".client-secret", String.class)
//                    .orElseThrow(() -> new IllegalStateException("Missing OAuth2 client-secret for: " + regId));
//
//            RestTemplate tokenRestTemplate = new RestTemplate();
//            RestTemplate configRestTemplate = new RestTemplate();
//
//            configRestTemplate.getInterceptors().add((request, body, execution) -> {
//                String token = getAccessToken(tokenRestTemplate, tokenUri, clientId, clientSecret);
//                request.getHeaders().setBearerAuth(token);
//                return execution.execute(request, body);
//            });
//
//            return configRestTemplate;
//        });
//    }
//
//    private synchronized String getAccessToken(
//            RestTemplate restTemplate, String tokenUri, String clientId, String clientSecret) {
//        if (cachedToken != null && Instant.now().isBefore(tokenExpiresAt.minusSeconds(30))) {
//            return cachedToken;
//        }
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//        headers.setBasicAuth(clientId, clientSecret);
//
//        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
//        form.add("grant_type", "client_credentials");
//        form.add("scope", "config.read");
//
//        @SuppressWarnings("unchecked")
//        Map<String, Object> response = restTemplate.postForObject(
//                tokenUri, new HttpEntity<>(form, headers), Map.class);
//
//        if (response == null || !response.containsKey("access_token")) {
//            throw new IllegalStateException("Failed to obtain OAuth2 token from " + tokenUri);
//        }
//
//        this.cachedToken = (String) response.get("access_token");
//        long expiresIn = ((Number) response.getOrDefault("expires_in", 300)).longValue();
//        this.tokenExpiresAt = Instant.now().plusSeconds(expiresIn);
//        return this.cachedToken;
//    }
//}