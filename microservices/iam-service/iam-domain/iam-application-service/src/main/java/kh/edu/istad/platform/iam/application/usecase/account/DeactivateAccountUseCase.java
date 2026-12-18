package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.dto.command.DeactivateAccountCommand;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeactivateAccountUseCase {

    private final UserRepositoryPort userRepository;

    public void execute(DeactivateAccountCommand command) {
        User user = findUser(command.principal());
        user.deactivate(user.getUsername());
        userRepository.save(user);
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