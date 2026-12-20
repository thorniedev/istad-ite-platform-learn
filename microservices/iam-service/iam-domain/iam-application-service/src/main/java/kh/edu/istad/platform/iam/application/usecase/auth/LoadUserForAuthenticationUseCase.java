package kh.edu.istad.platform.iam.application.usecase.auth;

import kh.edu.istad.platform.iam.application.dto.result.AuthUserResult;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.user.GetUserAuthoritiesUseCase;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoadUserForAuthenticationUseCase {

    private final UserRepositoryPort userRepository;
    private final GetUserAuthoritiesUseCase getUserAuthoritiesUseCase;

    public AuthUserResult execute(String usernameOrEmail) {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + usernameOrEmail));

        // Auto-unlock if temporary brute-force lockout period has expired
        if (!user.isAccountNonLocked() && user.getLockedUntil() != null
                && java.time.Instant.now().isAfter(user.getLockedUntil())) {
            user.setAccountNonLocked(true);
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
            user = userRepository.save(user);
        }

        var authorities = getUserAuthoritiesUseCase.execute(user.getUuid());
        return new AuthUserResult(
                user.getId(),
                user.getUuid(),
                user.getUsername(),
                user.getPasswordHash(),
                user.isEnabled(),
                user.isAccountNonExpired(),
                user.isAccountNonLocked(),
                user.isCredentialsNonExpired(),
                authorities.effectivePermissions()
        );
    }
}
