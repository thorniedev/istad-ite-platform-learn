package kh.edu.istad.platform.iam.application.usecase.permission;

import kh.edu.istad.platform.iam.application.port.out.PermissionRepositoryPort;
import kh.edu.istad.platform.iam.domain.model.Permission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPermissionsUseCase {

    private final PermissionRepositoryPort permissionRepository;

    public List<Permission> execute() {
        return permissionRepository.findAll();
    }
}