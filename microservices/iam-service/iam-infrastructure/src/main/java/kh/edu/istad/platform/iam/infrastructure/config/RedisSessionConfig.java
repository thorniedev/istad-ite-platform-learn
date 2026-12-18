package kh.edu.istad.platform.iam.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisIndexedHttpSession;

@Configuration
@EnableRedisIndexedHttpSession(
        redisNamespace = "istad:iam:session",
        maxInactiveIntervalInSeconds = 1800 // Set TTL in seconds: 1800 = 30m, 3600 = 1h, 86400 = 24h
)
public class RedisSessionConfig {
    /**
     * 1800 = 30 minutes (Default)
     *
     *
     * 3600 = 1 hour
     *
     *
     * 7200 = 2 hours
     *
     *
     * 86400 = 24 hours (1 day)*/
}
