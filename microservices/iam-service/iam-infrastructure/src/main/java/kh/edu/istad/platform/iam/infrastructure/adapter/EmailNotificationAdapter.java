package kh.edu.istad.platform.iam.infrastructure.adapter;

import jakarta.mail.internet.MimeMessage;
import kh.edu.istad.platform.iam.application.port.out.EmailNotificationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;


@Slf4j
@Component
public class EmailNotificationAdapter implements EmailNotificationPort {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:kimchanthon46@gmail.com}")
    private String mailFrom;

    public EmailNotificationAdapter(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendSecurityNotice(String recipientEmail, String subject, String messageText) {
        if (mailSender == null) {
            log.error("[MAIL SENDER NULL] MailSender bean is not configured! Check spring.mail.* properties. Email to {} not sent.", recipientEmail);
            throw new IllegalStateException("Mail service is not configured.");
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(recipientEmail);
            message.setSubject(subject);
            message.setText(messageText);
            mailSender.send(message);
            log.info("Security email sent to: {}", recipientEmail);
        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", recipientEmail, ex.getMessage(), ex);
            throw new IllegalStateException("Failed to send email: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void sendHtmlEmail(String recipientEmail, String subject, String htmlContent) {
        if (mailSender == null) {
            log.error("[MAIL SENDER NULL] MailSender bean is not configured! Check spring.mail.* properties. Email to {} not sent.", recipientEmail);
            throw new IllegalStateException("Mail service is not configured.");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            boolean isMultipart = htmlContent.contains("cid:");
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, isMultipart, StandardCharsets.UTF_8.name());
            //MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
            helper.setFrom(mailFrom, "ISTAD IAM");
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // MUST be called before addInline()

            if (htmlContent.contains("cid:istadLogo")) {
                ClassPathResource logoResource = new ClassPathResource("images/istad-logo.png");
                if (logoResource.exists()) {
                    helper.addInline("istadLogo", logoResource, "image/png");
                }
            }

            mailSender.send(mimeMessage);
            log.info("HTML email sent to: {}", recipientEmail);
        } catch (Exception ex) {
            log.error("Failed to send HTML email to {}: {}", recipientEmail, ex.getMessage(), ex);
            throw new IllegalStateException("Failed to send email: " + ex.getMessage(), ex);
        }
    }

}