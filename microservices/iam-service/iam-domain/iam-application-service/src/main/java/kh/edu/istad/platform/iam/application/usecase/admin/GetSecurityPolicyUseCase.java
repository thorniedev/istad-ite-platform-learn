package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.port.out.SecurityPolicyRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.SecurityPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetSecurityPolicyUseCase {

    private final SecurityPolicyRepositoryPort securityPolicyPort;

    public SecurityPolicy execute() {
        return securityPolicyPort.getPolicy();
    }
}