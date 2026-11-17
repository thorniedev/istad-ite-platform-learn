package kh.edu.istad.platform.iam.infrastructure.adapter;

import kh.edu.istad.platform.iam.application.port.out.EmailNotificationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailNotificationAdapter implements EmailNotificationPort {

    private final MailSender mailSender;

    public EmailNotificationAdapter(@Autowired(required = false) MailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendSecurityNotice(String recipientEmail, String subject, String messageText) {
        if (mailSender == null) {
            log.info("[MOCK EMAIL] To: {} | Subject: {} | Message: {}", recipientEmail, subject, messageText);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipientEmail);
            message.setSubject(subject);
            message.setText(messageText);
            mailSender.send(message);
            log.info("Security email sent to: {}", recipientEmail);
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", recipientEmail, ex.getMessage());
        }
    }
}