package kh.edu.istad.platform.iam.application.port.out;

import kh.edu.istad.platform.iam.application.dto.result.AdminOverviewResult;

public interface AdminOverviewQueryPort {
    AdminOverviewResult getOverviewMetrics();
}