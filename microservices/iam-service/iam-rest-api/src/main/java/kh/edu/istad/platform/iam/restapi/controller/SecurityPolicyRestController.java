package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.servlet.http.HttpServletRequest;
import kh.edu.istad.platform.iam.application.port.out.AuditLogRepositoryPort;
import kh.edu.istad.platform.iam.application.usecase.admin.GetSecurityPolicyUseCase;
import kh.edu.istad.platform.iam.application.usecase.admin.UpdateSecurityPolicyUseCase;
import kh.edu.istad.platform.iam.domain.model.SecurityPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/security/policy")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or isAuthenticated()")
public class SecurityPolicyRestController {

    private final GetSecurityPolicyUseCase getSecurityPolicyUseCase;
    private final UpdateSecurityPolicyUseCase updateSecurityPolicyUseCase;
    private final AuditLogRepositoryPort auditLogPort;

    @GetMapping
    public SecurityPolicy getPolicy() {
        return getSecurityPolicyUseCase.execute();
    }

    @PutMapping
    public SecurityPolicy updatePolicy(
            Authentication authentication,
            @RequestBody SecurityPolicy request,
            HttpServletRequest httpRequest
    ) {
        String actor = authentication != null ? authentication.getName() : "admin";
        SecurityPolicy updated = updateSecurityPolicyUseCase.execute(request, actor);

        auditLogPort.record(
                actor,
                "UPDATE_SECURITY_POLICY",
                "SECURITY",
                "REALM_SECURITY_SETTINGS",
                "Updated Realm Password Policy (Min Length: " + updated.getMinPasswordLength() + ")",
                httpRequest.getRemoteAddr()
        );

        return updated;
    }
}