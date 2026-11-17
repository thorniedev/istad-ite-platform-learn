package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.dto.result.SocialAccountResult;
import kh.edu.istad.platform.iam.application.port.out.IdentityRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Identity;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetLinkedAccountsUseCase {

    private final UserRepositoryPort userRepository;
    private final IdentityRepositoryPort identityRepository;

    public List<SocialAccountResult> execute(String principal) {
        User user = findUser(principal);
        List<Identity> identities = identityRepository.findByUserId(user.getId());

        return identities.stream()
                .map(id -> new SocialAccountResult(
                        id.getUuid(),
                        id.getProvider().name().toLowerCase(),
                        id.getProviderSubject(),
                        id.getEmail(),
                        id.getDisplayName(),
                        id.getUsername(),
                        id.getPictureUrl(),
                        id.getLinkedAt()
                ))
                .toList();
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