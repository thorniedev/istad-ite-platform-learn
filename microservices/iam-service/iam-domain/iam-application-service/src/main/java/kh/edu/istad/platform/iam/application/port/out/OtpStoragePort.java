package kh.edu.istad.platform.iam.application.port.out;

import java.time.Duration;

public interface OtpStoragePort {
    void saveOtp(String userIdentifier, String otp, Duration duration);
    String getOtp(String userIdentifier);
    void deleteOtp(String userIdentifier);

    long incrementCounter(String key, Duration ttl);
    boolean exists(String key);
    void setFlag(String key, Duration ttl);
}