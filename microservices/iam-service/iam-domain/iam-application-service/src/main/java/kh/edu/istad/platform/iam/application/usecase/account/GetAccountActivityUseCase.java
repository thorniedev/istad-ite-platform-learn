package kh.edu.istad.platform.iam.application.usecase.account;

import kh.edu.istad.platform.iam.application.dto.result.AuditLogResult;
import kh.edu.istad.platform.iam.application.dto.result.LoginHistoryResult;
import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import kh.edu.istad.platform.iam.application.port.out.LoginHistoryRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAccountActivityUseCase {

    private final LoginHistoryRepositoryPort loginHistoryPort;
    private final AuditLogRepositoryPort auditLogPort;

    public record AccountActivityResponse(
            List<LoginHistoryResult> loginHistory,
            List<AuditLogResult> auditLogs
    ) {}

    public AccountActivityResponse execute(String username) {
        List<LoginHistoryResult> logins = loginHistoryPort.findByUsername(username);
        List<AuditLogResult> audits = auditLogPort.findByTargetUser(username);
        return new AccountActivityResponse(logins, audits);
    }
}