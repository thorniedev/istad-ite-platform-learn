package kh.edu.istad.platform.iam.restapi.dto;

import kh.edu.istad.platform.iam.application.dto.result.AuditLogResult;
import kh.edu.istad.platform.iam.application.dto.result.LoginHistoryResult;

import java.util.List;

public record ActivityResponse(
        List<LoginHistoryResult> loginHistory,
        List<AuditLogResult> auditLogs
) {}