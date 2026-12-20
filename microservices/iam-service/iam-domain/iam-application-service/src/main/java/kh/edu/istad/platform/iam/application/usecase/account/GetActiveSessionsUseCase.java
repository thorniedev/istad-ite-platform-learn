package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetActiveSessionsUseCase {

    private final UserSessionRepositoryPort sessionRepositoryPort;

    public List<UserSessionResult> execute(String principal, String currentSessionId) {
        return sessionRepositoryPort.findActiveSessions(principal, currentSessionId);
    }

}
