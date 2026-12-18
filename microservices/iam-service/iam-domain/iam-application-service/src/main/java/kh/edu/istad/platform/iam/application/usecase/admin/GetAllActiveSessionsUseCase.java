package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllActiveSessionsUseCase {

    private final UserSessionRepositoryPort sessionRepositoryPort;

    public List<UserSessionResult> execute() {
        return sessionRepositoryPort.findAllActiveSessions();
    }
}