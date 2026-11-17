package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.validation.Valid;
import kh.edu.istad.platform.iam.application.usecase.permission.CreatePermissionUseCase;
import kh.edu.istad.platform.iam.application.usecase.permission.DeletePermissionUseCase;
import kh.edu.istad.platform.iam.application.usecase.permission.GetPermissionsUseCase;
import kh.edu.istad.platform.iam.domain.model.Permission;
import kh.edu.istad.platform.iam.restapi.dto.CreatePermissionRequest;
import kh.edu.istad.platform.iam.restapi.dto.PermissionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class PermissionRestController {

    private final GetPermissionsUseCase getPermissionsUseCase;
    private final CreatePermissionUseCase createPermissionUseCase;
    private final DeletePermissionUseCase deletePermissionUseCase;

    @GetMapping
    public List<PermissionResponse> getPermissions() {
        return getPermissionsUseCase.execute().stream()
                .map(p -> new PermissionResponse(
                        p.getUuid(),
                        p.getName(),
                        p.getResource(),
                        p.getAction(),
                        p.getDescription(),
                        p.isSystem()
                ))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PermissionResponse createPermission(@Valid @RequestBody CreatePermissionRequest request) {
        Permission permission = createPermissionUseCase.execute(request.resource(), request.action(), request.description());
        return new PermissionResponse(
                permission.getUuid(),
                permission.getName(),
                permission.getResource(),
                permission.getAction(),
                permission.getDescription(),
                permission.isSystem()
        );
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePermission(@PathVariable UUID uuid) {
        deletePermissionUseCase.execute(uuid);
    }
}