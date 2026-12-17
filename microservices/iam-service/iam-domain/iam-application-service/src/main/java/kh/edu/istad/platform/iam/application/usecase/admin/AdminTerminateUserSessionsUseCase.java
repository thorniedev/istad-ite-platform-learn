package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminTerminateUserSessionsUseCase {

    private final UserSessionRepositoryPort sessionRepositoryPort;
    private final AuditLogRepositoryPort auditLogPort;

    public void execute(String targetUsername, String adminUsername, String ipAddress) {
        sessionRepositoryPort.terminateAllSessions(targetUsername, null);
        auditLogPort.record(
                adminUsername,
                "ADMIN_TERMINATE_ALL_SESSIONS",
                "SECURITY",
                targetUsername,
                "Administrator terminated all active sessions for user: @" + targetUsername,
                ipAddress
        );
    }
}