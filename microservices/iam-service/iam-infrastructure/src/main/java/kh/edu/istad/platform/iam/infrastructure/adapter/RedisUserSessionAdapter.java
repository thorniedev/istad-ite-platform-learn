package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.dto.result.UserSessionResult;
import kh.edu.istad.platform.iam.application.port.out.UserSessionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUserSessionAdapter implements UserSessionRepositoryPort {

    private final FindByIndexNameSessionRepository<? extends Session> sessionRepository;
    private final StringRedisTemplate redisTemplate;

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
            return b.lastAccessedTime().compareTo(a.lastAccessedTime());
        });

        return resultList;
    }

    @Override
    public List<UserSessionResult> findAllActiveSessions() {
        List<UserSessionResult> allSessions = new ArrayList<>();
        try {
            // Match any principal index key regardless of namespace
            Set<String> keys = redisTemplate.keys("*index*PRINCIPAL_NAME_INDEX_NAME:*");
            if (keys != null && !keys.isEmpty()) {
                for (String key : keys) {
                    String principal = key.substring(key.lastIndexOf(':') + 1);
                    allSessions.addAll(findActiveSessions(principal, null));
                }
            }
        } catch (Exception ex) {
            log.warn("Could not scan Redis principal index: {}", ex.getMessage());
        }

        allSessions.sort((a, b) -> b.lastAccessedTime().compareTo(a.lastAccessedTime()));
        return allSessions;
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