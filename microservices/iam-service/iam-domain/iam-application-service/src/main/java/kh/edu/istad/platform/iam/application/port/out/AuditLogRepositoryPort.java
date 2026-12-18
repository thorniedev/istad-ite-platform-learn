package kh.edu.istad.platform.iam.application.port.out;

import kh.edu.istad.platform.iam.application.dto.result.AuditLogResult;

import java.util.List;

public interface AuditLogRepositoryPort {
    void record(String actor, String action, String category, String targetUser, String details, String ip);
    List<AuditLogResult> findByTargetUser(String username);
    List<AuditLogResult> findAll();
}