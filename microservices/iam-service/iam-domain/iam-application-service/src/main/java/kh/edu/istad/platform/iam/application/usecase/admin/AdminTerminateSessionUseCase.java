package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminTerminateSessionUseCase {

    private final UserSessionRepositoryPort sessionRepositoryPort;
    private final AuditLogRepositoryPort auditLogPort;

    public void execute(String sessionId, String adminUsername, String targetUser, String ipAddress) {
        sessionRepositoryPort.terminateSession(sessionId);
        auditLogPort.record(
                adminUsername,
                "ADMIN_TERMINATE_SESSION",
                "SECURITY",
                targetUser != null && !targetUser.isBlank() ? targetUser : "UNKNOWN",
                "Administrator terminated session: " + sessionId,
                ipAddress
        );
    }
}