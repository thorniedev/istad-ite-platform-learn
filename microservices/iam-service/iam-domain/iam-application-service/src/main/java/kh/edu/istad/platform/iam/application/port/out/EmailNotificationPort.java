package kh.edu.istad.platform.iam.application.port.out;

public interface EmailNotificationPort {
    void sendSecurityNotice(String recipientEmail, String subject, String messageText);
}