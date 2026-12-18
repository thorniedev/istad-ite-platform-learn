package kh.edu.istad.platform.iam.application.usecase.identity;

import kh.edu.istad.platform.iam.application.dto.command.FederatedIdentityCommand;
import kh.edu.istad.platform.iam.application.dto.result.AuthUserResult;
import kh.edu.istad.platform.iam.application.port.out.IdentityRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.RoleRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.user.GetUserAuthoritiesUseCase;
import kh.edu.istad.platform.iam.domain.model.Identity;
import kh.edu.istad.platform.iam.domain.model.Role;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.domain.model.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindOrProvisionFederatedUserUseCase {

    private final IdentityRepositoryPort identityRepository;
    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final GetUserAuthoritiesUseCase getUserAuthoritiesUseCase;

    public AuthUserResult execute(FederatedIdentityCommand command) {

        Instant now = Instant.now();

        // Check if this social provider identity already exists
        Identity identity = identityRepository.findByProviderAndProviderSubject(
                command.provider(), command.providerSubject()
        ).map(existing -> {
            existing.setLastLoginAt(now);
            existing.setUpdatedAt(now);
            existing.setAttributes(command.attributes());
            return identityRepository.save(existing);
        }).orElseGet(() -> {
            // Not linked yet -> Find or create the user by verified email
            User user = userRepository.findByEmail(command.email().toLowerCase())
                    .map(existingUser -> {
                        // If user previously registered normally without verifying email, auto-verify via Google
                        if (!existingUser.isEmailVerified() && command.emailVerified()) {
                            existingUser.setEmailVerified(true);
                            existingUser.setEnabled(true);
                            existingUser.setUpdatedAt(now);
                            return userRepository.save(existingUser);
                        }
                        return existingUser;
                    })
                    .orElseGet(() -> createFederatedUser(command, now));
            // Link this social provider identity to the user
            Identity newIdentity = Identity.builder()
                    .uuid(UUID.randomUUID())
                    .userId(user.getId())
                    .provider(command.provider())
                    .providerSubject(command.providerSubject())
                    .email(command.email())
                    .emailVerified(command.emailVerified())
                    .displayName(command.displayName())
                    .username(command.username())
                    .pictureUrl(command.pictureUrl())
                    .attributes(command.attributes())
                    .linkedAt(now)
                    .lastLoginAt(now)
                    .createdAt(now)
                    .createdBy("FEDERATION")
                    .updatedAt(now)
                    .updatedBy("FEDERATION")
                    .build();

            return identityRepository.save(newIdentity);
        });


        User user = userRepository.findById(identity.getUserId())
                .orElseThrow(() -> new IllegalStateException("User not found for identity"));

        // If user doesn't have a picture yet, sync the Google/GitHub profile picture
        if ((user.getPictureUrl() == null || user.getPictureUrl().isBlank())
                && command.pictureUrl() != null && !command.pictureUrl().isBlank()) {
            user.setPictureUrl(command.pictureUrl());
            user.setUpdatedAt(now);
            user = userRepository.save(user);
        }

        // Build full authentication authorities (roles + effective permissions)
        var authoritiesResult = getUserAuthoritiesUseCase.execute(user.getUuid());
        return new AuthUserResult(
                user.getId(),
                user.getUuid(),
                user.getUsername(),
                user.getPasswordHash(),
                user.isEnabled(),
                user.isAccountNonExpired(),
                user.isAccountNonLocked(),
                user.isCredentialsNonExpired(),
                authoritiesResult.effectivePermissions()
        );
    }

    private User createFederatedUser(FederatedIdentityCommand cmd, Instant now) {
        Role defaultRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Default USER role not found"));
        String baseUsername = (cmd.username() != null && !cmd.username().isBlank())
                ? cmd.username()
                : cmd.email().split("@")[0];

        // Ensure unique username if another user has the same prefix
        String candidateUsername = baseUsername;
        int counter = 1;
        while (userRepository.findByUsername(candidateUsername).isPresent()) {
            candidateUsername = baseUsername + counter++;
        }

        // Extract given_name and family_name (both are NOT NULL in PostgreSQL users table)
        String givenName = null;
        String familyName = null;
        if (cmd.attributes() != null) {
            Object gn = cmd.attributes().get("given_name");
            Object fn = cmd.attributes().get("family_name");
            if (gn != null) givenName = gn.toString();
            if (fn != null) familyName = fn.toString();
        }

        // Fallback: split displayName ("Chanthorn Kim" -> "Chanthorn", "Kim")
        if (givenName == null || givenName.isBlank()) {
            if (cmd.displayName() != null && !cmd.displayName().isBlank()) {
                String[] parts = cmd.displayName().trim().split("\\s+", 2);
                givenName = parts[0];
                if (familyName == null && parts.length > 1) {
                    familyName = parts[1];
                }
            } else {
                givenName = candidateUsername;
            }
        }
        if (familyName == null || familyName.isBlank()) {
            familyName = givenName;
        }

        User newUser = User.builder()
                .uuid(UUID.randomUUID())
                .username(candidateUsername)
                .email(cmd.email().toLowerCase())
                .emailVerified(cmd.emailVerified())
                .passwordHash(null)
                .givenName(givenName)
                .familyName(familyName)
                .pictureUrl(cmd.pictureUrl())
                .locale("en")
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .createdAt(now)
                .createdBy("FEDERATION")
                .updatedAt(now)
                .updatedBy("FEDERATION")
                .build();
        UserRole userRole = UserRole.builder()
                .role(defaultRole)
                .assignedAt(now)
                .assignedBy("SYSTEM")
                .build();
        newUser.getRoles().add(userRole);

        return userRepository.save(newUser);

    }
}
