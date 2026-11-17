package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.validation.Valid;
import kh.edu.istad.platform.iam.application.usecase.role.CreateRoleUseCase;
import kh.edu.istad.platform.iam.application.usecase.role.DeleteRoleUseCase;
import kh.edu.istad.platform.iam.application.usecase.role.GetRolesUseCase;
import kh.edu.istad.platform.iam.domain.model.Role;
import kh.edu.istad.platform.iam.restapi.dto.CreateRoleRequest;
import kh.edu.istad.platform.iam.restapi.dto.RoleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class RoleRestController {

    private final GetRolesUseCase getRolesUseCase;
    private final CreateRoleUseCase createRoleUseCase;
    private final DeleteRoleUseCase deleteRoleUseCase;

    @GetMapping
    public List<RoleResponse> getRoles() {
        return getRolesUseCase.execute().stream()
                .map(r -> new RoleResponse(
                        r.getUuid(),
                        r.getName(),
                        r.getDescription(),
                        r.isSystem(),
                        r.isActive(),
                        r.getPermissions().stream().map(rp -> rp.getPermission().getName()).toList()
                ))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoleResponse createRole(@Valid @RequestBody CreateRoleRequest request) {
        Role role = createRoleUseCase.execute(request.name(), request.description());
        return new RoleResponse(
                role.getUuid(),
                role.getName(),
                role.getDescription(),
                role.isSystem(),
                role.isActive(),
                List.of()
        );
    }

    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable UUID uuid) {
        deleteRoleUseCase.execute(uuid);
    }
}