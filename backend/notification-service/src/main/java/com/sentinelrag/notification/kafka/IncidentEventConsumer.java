package com.sentinelrag.notification.kafka;

import com.sentinelrag.notification.service.EmailService;
import com.sentinelrag.notification.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class IncidentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(IncidentEventConsumer.class);
    private final EmailService emailService;
    private final WebhookService webhookService;

    public IncidentEventConsumer(EmailService emailService, WebhookService webhookService) {
        this.emailService = emailService;
        this.webhookService = webhookService;
    }

    @KafkaListener(topics = {"incident.declared", "incident.resolved"}, groupId = "notification-group")
    public void consume(Map<String, Object> event) {
        try {
            String status = (String) event.get("status");
            log.info("Received incident event: status={}", status);

            if ("DECLARED".equals(status)) {
                emailService.sendIncidentDeclaredEmail(event);
                webhookService.sendWebhook("incident.declared", event);
            } else if ("RESOLVED".equals(status)) {
                emailService.sendIncidentResolvedEmail(event);
                webhookService.sendWebhook("incident.resolved", event);
            }
        } catch (Exception e) {
            log.error("Failed to process incident notification: {}", e.getMessage(), e);
        }
    }
}
