package kh.edu.istad.platform.iam.config;


import kh.edu.istad.platform.iam.application.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.Objects;

@Configuration
public class TokenConfig {

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer(){
        return context -> {

            Authentication authentication = context.getPrincipal();

            if(authentication == null){
                return;
            }

            var principal = authentication.getPrincipal();
            String tokenType = context.getTokenType().getValue();

            // Populate claims into BOTH Access Token and ID Token
            boolean isTargetToken = OAuth2ParameterNames.ACCESS_TOKEN.equals(tokenType)
                    || OidcParameterNames.ID_TOKEN.equals(tokenType);
            if (!isTargetToken) {
                return;
            }
                if (principal instanceof CustomuserDetails customuserDetails) {
                    User user = customuserDetails.getUser();
                    context.getClaims().claims(claims -> {
                        claims.put("preferred_username", user.getUsername());
                        if (user.getEmail() != null) {
                            claims.put("email", user.getEmail());
                        }
                        claims.put("given_name", user.getGivenName());
                        claims.put("family_name", user.getFamilyName());
                        claims.put("authorities", customuserDetails.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList());
                    });
                } else if (principal instanceof OidcUser oidcUser) {
                    context.getClaims().claims(claims -> {
                        String username = oidcUser.getFullName() != null
                                ? oidcUser.getFullName()
                                : (oidcUser.getPreferredUsername() != null ? oidcUser.getPreferredUsername() : oidcUser.getName());
                        claims.put("preferred_username", username);
                        if (oidcUser.getEmail() != null) {
                            claims.put("email", oidcUser.getEmail());
                        }
                        claims.put("given_name", oidcUser.getGivenName());
                        claims.put("family_name", oidcUser.getFamilyName());
                        claims.put("authorities", oidcUser.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList());
                     });
                }


            /** Old
             * if(principal instanceof UserDetails user){
             *                 if(OAuth2ParameterNames.ACCESS_TOKEN.equals(context.getTokenType().getValue())){
             *                     context.getClaims()
             *                             .claims(claim -> {
             *                                 claim.put("preferred_username", user.getUsername());
             *                                 claim.put("authorities", user.getAuthorities());
             *                             });
             *                 }
             *             }
             * */

        };
    }

}
