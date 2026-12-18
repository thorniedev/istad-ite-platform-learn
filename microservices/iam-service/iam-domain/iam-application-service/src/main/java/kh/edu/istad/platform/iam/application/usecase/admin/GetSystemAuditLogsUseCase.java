package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.result.AuditLogResult;
import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetSystemAuditLogsUseCase {

    private final AuditLogRepositoryPort auditLogPort;

    public List<AuditLogResult> execute() {
        return auditLogPort.findAll();
    }
}