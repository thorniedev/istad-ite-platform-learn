package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TerminateAllSessionsUseCase {

    private final UserSessionRepositoryPort sessionRepositoryPort;

    public void execute(String principal, String exceptSessionId) {
        sessionRepositoryPort.terminateAllSessions(principal, exceptSessionId);
    }

}