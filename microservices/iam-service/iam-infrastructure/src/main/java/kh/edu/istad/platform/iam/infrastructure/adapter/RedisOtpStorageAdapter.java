package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.port.out.OtpStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RedisOtpStorageAdapter implements OtpStoragePort {

    private final StringRedisTemplate redisTemplate;
    private static final String DEFAULT_PREFIX = "istad:2fa:otp:";

    private String resolveKey(String userIdentifier) {
        if (userIdentifier.startsWith("istad:")) {
            return userIdentifier;
        }
        return DEFAULT_PREFIX + userIdentifier;
    }

    @Override
    public void saveOtp(String userIdentifier, String otp, Duration duration) {
        redisTemplate.opsForValue().set(resolveKey(userIdentifier), otp, duration);
    }

    @Override
    public String getOtp(String userIdentifier) {
        return redisTemplate.opsForValue().get(resolveKey(userIdentifier));
    }

    @Override
    public void deleteOtp(String userIdentifier) {
        redisTemplate.delete(resolveKey(userIdentifier));
    }

    @Override
    public long incrementCounter(String key, Duration ttl) {
        String resolved = resolveKey(key);
        Long count = redisTemplate.opsForValue().increment(resolved);
        if (count != null && count == 1L) {
            redisTemplate.expire(resolved, ttl);
        }
        return count != null ? count : 1L;
    }

    @Override
    public boolean exists(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(resolveKey(key)));
    }

    @Override
    public void setFlag(String key, Duration ttl) {
        redisTemplate.opsForValue().set(resolveKey(key), "1", ttl);
    }
}