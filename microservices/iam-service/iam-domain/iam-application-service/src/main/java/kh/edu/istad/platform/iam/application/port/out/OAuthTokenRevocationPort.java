package kh.edu.istad.platform.iam.application.port.out;

public interface OAuthTokenRevocationPort {
    void revokeAllByPrincipal(String principalName);
}