package kh.edu.istad.platform.iam.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import kh.edu.istad.platform.iam.application.dto.command.FederatedIdentityCommand;
import kh.edu.istad.platform.iam.application.dto.result.AuthUserResult;
import kh.edu.istad.platform.iam.application.usecase.identity.FindOrProvisionFederatedUserUseCase;
import kh.edu.istad.platform.iam.domain.valueobject.SocialProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequiredArgsConstructor
public class TelegramAuthController {

    private final FindOrProvisionFederatedUserUseCase federatedUserUseCase;

    @Value("${telegram.bot-token:9138081605:AAHwnRYk1besm0EBxKkS4GoAKpnkWTMooWc}")
    private String telegramBotToken;

    @GetMapping("/auth/telegram/callback")
    public String handleTelegramCallback(
            @RequestParam Map<String, String> allParams,
            HttpServletRequest request
    ) {
        log.info("Handling Telegram widget authentication callback...");
        String receivedHash = allParams.get("hash");
        if (receivedHash == null || !verifyTelegramHash(allParams, receivedHash, telegramBotToken)) {
            log.error("Telegram callback failed: Invalid signature hash");
            return "redirect:/login?error=Invalid+Telegram+signature";
        }

        String telegramId = allParams.get("id");
        String firstName = allParams.getOrDefault("first_name", "Telegram");
        String lastName = allParams.getOrDefault("last_name", "User");
        String username = allParams.getOrDefault("username", "tg_" + telegramId);
        String photoUrl = allParams.get("photo_url");
        String displayName = (firstName + " " + lastName).trim();

        Map<String, Object> attributes = new HashMap<>(allParams);
        attributes.put("sub", telegramId);
        attributes.put("name", displayName);
        attributes.put("given_name", firstName);
        attributes.put("family_name", lastName);
        if (photoUrl != null) attributes.put("picture", photoUrl);

        try {
            FederatedIdentityCommand command = new FederatedIdentityCommand(
                    SocialProvider.TELEGRAM,
                    telegramId,
                    username + "@telegram.local",
                    true,
                    displayName,
                    username,
                    photoUrl,
                    attributes
            );

            AuthUserResult authUser = federatedUserUseCase.execute(command);

            List<SimpleGrantedAuthority> authorities = authUser.authorities().stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();

            var auth = new UsernamePasswordAuthenticationToken(
                    authUser.username(),
                    null,
                    authorities
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            request.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

            log.info("Telegram authentication successful for user: {}", authUser.username());
            return "redirect:/";
        } catch (Exception ex) {
            log.error("Telegram provisioning failed", ex);
            return "redirect:/login?error=" + ex.getMessage();
        }
    }

    private boolean verifyTelegramHash(Map<String, String> params, String hash, String botToken) {
        try {
            String dataCheckString = params.entrySet().stream()
                    .filter(e -> !e.getKey().equals("hash"))
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .collect(Collectors.joining("\n"));

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] secretKey = md.digest(botToken.getBytes(StandardCharsets.UTF_8));

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            byte[] hmac = mac.doFinal(dataCheckString.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hmac).equalsIgnoreCase(hash);
        } catch (Exception e) {
            log.error("Error verifying Telegram hash", e);
            return false;
        }
    }
}