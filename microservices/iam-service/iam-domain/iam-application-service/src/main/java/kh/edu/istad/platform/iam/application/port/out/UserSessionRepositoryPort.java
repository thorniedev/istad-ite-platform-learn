package kh.edu.istad.platform.iam.application.port.out;

import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;

import java.util.List;

public interface UserSessionRepositoryPort {

    List<UserSessionResult> findActiveSessions(String principal, String currentSessionId);

    List<UserSessionResult> findAllActiveSessions();

    void terminateSession(String sessionId);

    void terminateAllSessions(String principal, String exceptSessionId);


}
