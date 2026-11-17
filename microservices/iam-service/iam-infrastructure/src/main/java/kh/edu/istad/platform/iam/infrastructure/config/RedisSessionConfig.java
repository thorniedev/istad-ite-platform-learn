package kh.edu.istad.platform.iam.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisIndexedHttpSession;

@Configuration
@EnableRedisIndexedHttpSession(redisNamespace = "istad:iam:session")
public class RedisSessionConfig {
}
