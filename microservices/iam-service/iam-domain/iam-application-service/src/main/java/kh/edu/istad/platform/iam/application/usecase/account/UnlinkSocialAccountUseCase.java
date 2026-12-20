package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.dto.command.UnlinkSocialAccountCommand;
import kh.edu.istad.platform.iam.application.port.out.IdentityRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Identity;
import kh.edu.istad.platform.iam.domain.model.User;
import kh.edu.istad.platform.iam.domain.valueobject.SocialProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UnlinkSocialAccountUseCase {

    private final UserRepositoryPort userRepository;
    private final IdentityRepositoryPort identityRepository;

    public void execute(UnlinkSocialAccountCommand command) {
        User user = findUser(command.principal());
        List<Identity> identities = identityRepository.findByUserId(user.getId());

        // Safety check: Cannot unlink the last remaining sign-in method
        boolean hasPassword = user.getPasswordHash() != null && !user.getPasswordHash().isBlank();
        if (!hasPassword && identities.size() <= 1) {
            throw new IllegalStateException("Cannot unlink the only sign-in method. Please set a password first.");
        }

        SocialProvider targetProvider;
        try {
            targetProvider = SocialProvider.valueOf(command.provider().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported social provider: " + command.provider());
        }

        Identity targetIdentity = identities.stream()
                .filter(id -> id.getProvider() == targetProvider)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Social account not linked: " + command.provider()));

        identityRepository.delete(targetIdentity);
    }

    private User findUser(String identifier) {
        try {
            UUID uuid = UUID.fromString(identifier);
            return userRepository.findByUuid(uuid)
                    .or(() -> userRepository.findByUsernameOrEmail(identifier))
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + identifier));
        } catch (IllegalArgumentException e) {
            return userRepository.findByUsernameOrEmail(identifier)
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + identifier));
        }
    }
}