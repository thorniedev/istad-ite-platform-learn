package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.dto.command.UpdateUserProfileCommand;
import kh.edu.istad.platform.iam.application.dto.result.UserProfileResult;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UpdateUserProfileUseCase {

    private final UserRepositoryPort userRepository;

    public UserProfileResult execute(UpdateUserProfileCommand command) {
        User user = findUser(command.principal());
        user.updateProfile(
                command.givenName(),
                command.familyName(),
                command.nickname(),
                command.phoneNumber(),
                command.locale(),
                command.pictureUrl()
        );
        User saved = userRepository.save(user);
        return UserProfileResult.from(saved);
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