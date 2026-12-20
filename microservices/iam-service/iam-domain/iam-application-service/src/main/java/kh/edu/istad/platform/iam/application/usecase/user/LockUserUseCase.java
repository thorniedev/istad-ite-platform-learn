package kh.edu.istad.platform.iam.application.usecase.user;

import kh.edu.istad.platform.iam.application.port.out.OAuthTokenRevocationPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LockUserUseCase {

    private final UserRepositoryPort userRepository;
    private final UserSessionRepositoryPort userSessionRepository;
    private final OAuthTokenRevocationPort oauthTokenRevocationPort;

    public void execute(UUID userUuid) {
        User user = userRepository.findByUuid(userUuid)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userUuid));
        user.setAccountNonLocked(false);
        userRepository.save(user);
        userSessionRepository.terminateAllSessions(user.getUsername(), null);
        oauthTokenRevocationPort.revokeAllByPrincipal(user.getUsername());
    }
}