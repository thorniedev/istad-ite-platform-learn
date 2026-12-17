package kh.edu.istad.platform.iam.application.port.out;

import kh.edu.istad.platform.iam.domain.model.SecurityPolicy;

public interface SecurityPolicyRepositoryPort {
    SecurityPolicy getPolicy();
    SecurityPolicy savePolicy(SecurityPolicy policy, String updatedBy);
}