package kh.edu.istad.platform.iam.infrastructure.social;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kh.edu.istad.platform.iam.application.dto.command.FederatedIdentityCommand;
import kh.edu.istad.platform.iam.application.dto.result.AuthUserResult;
import kh.edu.istad.platform.iam.application.usecase.identity.FindOrProvisionFederatedUserUseCase;
import kh.edu.istad.platform.iam.domain.valueobject.SocialProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class FederatedAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final FindOrProvisionFederatedUserUseCase federatedUserUseCase;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public FederatedAuthenticationSuccessHandler(
            FindOrProvisionFederatedUserUseCase federatedUserUseCase,
            @Lazy OAuth2AuthorizedClientService authorizedClientService
    ) {
        this.federatedUserUseCase = federatedUserUseCase;
        this.authorizedClientService = authorizedClientService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, jakarta.servlet.ServletException {
        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            String clientRegistrationId = oauthToken.getAuthorizedClientRegistrationId().toUpperCase();
            SocialProvider provider = SocialProvider.valueOf(clientRegistrationId);
            OAuth2User oauth2User = oauthToken.getPrincipal();

            String providerSubject = oauth2User.getName();
            String email = oauth2User.getAttribute("email");
            String displayName = oauth2User.getAttribute("name");
            String pictureUrl = oauth2User.getAttribute("avatar_url"); // GitHub
            if (pictureUrl == null) pictureUrl = oauth2User.getAttribute("picture"); // Google
            String username = oauth2User.getAttribute("login"); // GitHub username

            // If GitHub email is private (null), retrieve verified primary email from GitHub /user/emails API
            if ((email == null || email.isBlank()) && provider == SocialProvider.GITHUB && authorizedClientService != null) {
                try {
                    OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                            oauthToken.getAuthorizedClientRegistrationId(),
                            oauthToken.getName()
                    );
                    if (client != null && client.getAccessToken() != null) {
                        email = fetchGitHubPrimaryEmail(client.getAccessToken().getTokenValue());
                    }
                } catch (Exception e) {
                    log.warn("Could not retrieve GitHub primary email: {}", e.getMessage());
                }
            }

            // Sanitize attributes: Convert Instant objects to ISO-8601 strings
            Map<String, Object> sanitizedAttributes = new HashMap<>();
            if (oauth2User.getAttributes() != null) {
                oauth2User.getAttributes().forEach((key, val) -> {
                    if (val instanceof Instant instant) {
                        sanitizedAttributes.put(key, instant.toString());
                    } else {
                        sanitizedAttributes.put(key, val);
                    }
                });
            }

            FederatedIdentityCommand command = new FederatedIdentityCommand(
                    provider,
                    providerSubject,
                    email != null ? email : providerSubject + "@" + provider.name().toLowerCase() + ".local",
                    email != null,
                    displayName,
                    username,
                    pictureUrl,
                    sanitizedAttributes
            );

            AuthUserResult authUser = federatedUserUseCase.execute(command);
            List<GrantedAuthority> authorities = new ArrayList<>(
                    authUser.authorities().stream()
                            .map(SimpleGrantedAuthority::new)
                            .toList());

            authorities.add(FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.AUTHORIZATION_CODE_AUTHORITY));

            User user = (User) User.builder()
                    .username(authUser.username())
                    .password("")
                    .disabled(!authUser.enabled())
                    .accountExpired(!authUser.accountNonExpired())
                    .accountLocked(!authUser.accountNonLocked())
                    .credentialsExpired(!authUser.credentialsNonExpired())
                    .authorities(authorities)
                    .build();

            UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
                    user,
                    null,
                    authorities
            );

            // Explicitly set and save context to HttpSession / Redis repository
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(newAuth);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);
        }
        super.onAuthenticationSuccess(request, response, SecurityContextHolder.getContext().getAuthentication());
    }

    private String fetchGitHubPrimaryEmail(String accessToken) {
        try {
            RestClient restClient = RestClient.builder()
                    .baseUrl("https://api.github.com")
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                    .build();

            List<Map<String, Object>> emails = restClient.get()
                    .uri("/user/emails")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

            if (emails != null) {
                for (Map<String, Object> entry : emails) {
                    Boolean primary = Boolean.TRUE.equals(entry.get("primary"));
                    Boolean verified = Boolean.TRUE.equals(entry.get("verified"));
                    if (primary && verified) {
                        return (String) entry.get("email");
                    }
                }
                for (Map<String, Object> entry : emails) {
                    Boolean verified = Boolean.TRUE.equals(entry.get("verified"));
                    if (verified) {
                        return (String) entry.get("email");
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to fetch email list from GitHub API: {}", e.getMessage());
        }
        return null;
    }
}