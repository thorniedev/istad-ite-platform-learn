package kh.edu.istad.platform.iam.restapi.controller;

import kh.edu.istad.platform.iam.application.dto.result.AdminOverviewResult;
import kh.edu.istad.platform.iam.application.usecase.admin.GetAdminOverviewUseCase;
import kh.edu.istad.platform.iam.restapi.dto.AdminOverviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/overview")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AdminOverviewRestController {

    private final GetAdminOverviewUseCase getAdminOverviewUseCase;

    @GetMapping
    public AdminOverviewResponse getOverview() {
        AdminOverviewResult result = getAdminOverviewUseCase.execute();
        return new AdminOverviewResponse(
                result.totalUsers(),
                result.activeUsers(),
                result.totalRoles(),
                result.totalPermissions(),
                result.totalClients()
        );
    }
}