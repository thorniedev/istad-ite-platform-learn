package kh.edu.istad.platform.iam.restapi.controller;

import kh.edu.istad.platform.iam.application.dto.result.AuditLogResult;
import kh.edu.istad.platform.iam.application.usecase.admin.GetSystemAuditLogsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/audit")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AuditLogRestController {

    private final GetSystemAuditLogsUseCase getSystemAuditLogsUseCase;

    @GetMapping
    public List<AuditLogResult> getAuditLogs() {
        return getSystemAuditLogsUseCase.execute();
    }
}