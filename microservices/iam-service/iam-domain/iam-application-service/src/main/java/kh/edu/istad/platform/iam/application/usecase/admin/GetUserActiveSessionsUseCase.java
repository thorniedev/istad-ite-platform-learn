package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;
import kh.edu.istad.platform.iam.application.port.out.UserRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetUserActiveSessionsUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final UserSessionRepositoryPort sessionRepositoryPort;

    public List<UserSessionResult> execute(UUID userUuid) {
        return userRepositoryPort.findByUuid(userUuid)
                .map(User::getUsername)
                .map(username -> sessionRepositoryPort.findActiveSessions(username, null))
                .orElse(Collections.emptyList());
    }
}