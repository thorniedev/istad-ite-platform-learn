package kh.edu.istad.platform.iam.restapi.controller;

import kh.edu.istad.platform.iam.application.usecase.account.GetAccountActivityUseCase;
import kh.edu.istad.platform.iam.restapi.dto.ActivityResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/account/activity")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AccountActivityRestController {

    private final GetAccountActivityUseCase getActivityUseCase;

    @GetMapping
    public ActivityResponse getActivity(Authentication authentication) {
        var data = getActivityUseCase.execute(authentication.getName());
        return new ActivityResponse(data.loginHistory(), data.auditLogs());
    }
}