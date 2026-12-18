package kh.edu.istad.platform.iam.application.port.out;

import kh.edu.istad.platform.iam.application.dto.result.LoginHistoryResult;

import java.util.List;

public interface LoginHistoryRepositoryPort {
    void recordLogin(String username, String ip, String userAgent, String browser, String os, String location, boolean success, String reason);
    List<LoginHistoryResult> findByUsername(String username);
    List<LoginHistoryResult> findRecentAll();
}