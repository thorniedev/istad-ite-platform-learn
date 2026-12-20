package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.port.out.SecurityPolicyRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.SecurityPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateSecurityPolicyUseCase {

    private final SecurityPolicyRepositoryPort securityPolicyPort;

    public SecurityPolicy execute(SecurityPolicy policy, String updatedBy) {
        return securityPolicyPort.savePolicy(policy, updatedBy);
    }
}