package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.dto.command.ChangePasswordCommand;
import kh.edu.istad.platform.iam.application.port.out.PasswordHasherPort;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ChangeUserPasswordUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;

    public void execute(ChangePasswordCommand command) {
        User user = findUser(command.principal());

        if (command.newPassword() == null || command.newPassword().length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters long.");
        }
        if (!command.newPassword().equals(command.confirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation password do not match.");
        }

        // Validate current password if existing password is set
        if (user.getPasswordHash() != null && !user.getPasswordHash().isBlank()) {
            if (command.currentPassword() == null || !passwordHasher.matches(command.currentPassword(), user.getPasswordHash())) {
                throw new IllegalArgumentException("Current password is incorrect.");
            }
        }

        String encodedPassword = passwordHasher.encode(command.newPassword());
        user.changePassword(encodedPassword);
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