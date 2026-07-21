package com.sentinelrag.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendIncidentDeclaredEmail(Map<String, Object> event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("team@sentinelrag.io");
            message.setSubject("🚨 INCIDENT DECLARED: " + event.getOrDefault("title", "Unknown"));
            message.setText(String.format("""
                    A new incident has been declared:
                    
                    Title: %s
                    Severity: %s
                    Service: %s
                    
                    Join the war room immediately.
                    """,
                    event.getOrDefault("title", "N/A"),
                    event.getOrDefault("severity", "N/A"),
                    event.getOrDefault("serviceTag", "N/A")));
            message.setFrom("noreply@sentinelrag.io");
            mailSender.send(message);
            log.info("Sent incident declared email for: {}", event.get("title"));
        } catch (Exception e) {
            log.error("Failed to send incident email: {}", e.getMessage());
        }
    }

    public void sendIncidentResolvedEmail(Map<String, Object> event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("team@sentinelrag.io");
            message.setSubject("✅ INCIDENT RESOLVED: " + event.getOrDefault("title", "Unknown"));
            message.setText(String.format("""
                    An incident has been resolved:
                    
                    Title: %s
                    Severity: %s
                    Service: %s
                    
                    A postmortem draft will be auto-generated shortly.
                    """,
                    event.getOrDefault("title", "N/A"),
                    event.getOrDefault("severity", "N/A"),
                    event.getOrDefault("serviceTag", "N/A")));
            message.setFrom("noreply@sentinelrag.io");
            mailSender.send(message);
            log.info("Sent incident resolved email for: {}", event.get("title"));
        } catch (Exception e) {
            log.error("Failed to send resolved email: {}", e.getMessage());
        }
    }

    public void sendPostmortemDraftedEmail(Map<String, Object> event) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("team@sentinelrag.io");
            message.setSubject("📝 POSTMORTEM DRAFT READY: " + event.getOrDefault("incidentId", ""));
            message.setText("A postmortem draft has been auto-generated and is ready for review.");
            message.setFrom("noreply@sentinelrag.io");
            mailSender.send(message);
            log.info("Sent postmortem drafted email");
        } catch (Exception e) {
            log.error("Failed to send postmortem email: {}", e.getMessage());
        }
    }

    public boolean sendTestEmail() {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("test@sentinelrag.io");
            message.setSubject("SentinelRAG Test Email");
            message.setText("If you receive this, email notifications are working correctly.");
            message.setFrom("noreply@sentinelrag.io");
            mailSender.send(message);
            return true;
        } catch (Exception e) {
            log.error("Test email failed: {}", e.getMessage());
            return false;
        }
    }
}
