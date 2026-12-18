package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.result.AdminOverviewResult;
import kh.edu.istad.platform.iam.application.port.out.AdminOverviewQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetAdminOverviewUseCase {

    private final AdminOverviewQueryPort overviewQueryPort;

    public AdminOverviewResult execute() {
        return overviewQueryPort.getOverviewMetrics();
    }
}