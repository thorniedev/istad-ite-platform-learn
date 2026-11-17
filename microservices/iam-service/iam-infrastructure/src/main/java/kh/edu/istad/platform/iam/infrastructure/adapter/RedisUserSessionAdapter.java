package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.session.Session;
import org.springframework.session.FindByIndexNameSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RedisUserSessionAdapter implements UserSessionRepositoryPort {

    private final FindByIndexNameSessionRepository<? extends Session> sessionRepository;

//    public RedisUserSessionAdapter(
//            @Autowired(required = false) FindByIndexNameSessionRepository<? extends Session> sessionRepository
//    ) {
//        this.sessionRepository = sessionRepository;
//    }


    @Override
    public List<UserSessionResult> findActiveSessions(String principal, String currentSessionId) {

        Map<String, ? extends Session> sessions = sessionRepository.findByPrincipalName(principal);
        if (sessions == null || sessions.isEmpty()) {
            return Collections.emptyList();
        }

        List<UserSessionResult> resultList = new ArrayList<>();
        for (Session session : sessions.values()) {
            String id = session.getId();
            String ip = session.getAttribute("ipAddress");
            String userAgent = session.getAttribute("userAgent");
            String browser = session.getAttribute("browser");
            String os = session.getAttribute("os");
            String deviceType = session.getAttribute("deviceType");
            String location = session.getAttribute("location");
            Instant creationTime = session.getCreationTime();
            Instant lastAccessedTime = session.getLastAccessedTime();
            boolean isCurrent = id.equals(currentSessionId);
            resultList.add(new UserSessionResult(
                    id,
                    principal,
                    ip != null ? ip : "127.0.0.1",
                    userAgent != null ? userAgent : "Browser",
                    browser != null ? browser : "Web Browser",
                    os != null ? os : "Unknown OS",
                    deviceType != null ? deviceType : "desktop",
                    location != null ? location : "Phnom Penh, Cambodia",
                    creationTime,
                    lastAccessedTime,
                    isCurrent
            ));
        }

        resultList.sort((a, b) -> {
            if (a.current()) return -1;
            if (b.current()) return 1;
            return a.lastAccessedTime().compareTo(b.lastAccessedTime());
        });

        return resultList;
    }

    @Override
    public void terminateSession(String sessionId) {
        sessionRepository.deleteById(sessionId);
    }

    @Override
    public void terminateAllSessions(String principal, String exceptSessionId) {
        Map<String, ? extends Session> sessions = sessionRepository.findByPrincipalName(principal);
        if (sessions != null) {
            for (String sessionId : sessions.keySet()) {
                if (exceptSessionId == null || !sessionId.equals(exceptSessionId)) {
                    sessionRepository.deleteById(sessionId);
                }
            }
        }
    }
}
