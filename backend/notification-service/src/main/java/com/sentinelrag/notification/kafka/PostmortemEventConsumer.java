package com.sentinelrag.notification.kafka;

import com.sentinelrag.notification.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PostmortemEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PostmortemEventConsumer.class);
    private final EmailService emailService;

    public PostmortemEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "postmortem.drafted", groupId = "notification-group")
    public void consume(Map<String, Object> event) {
        log.info("Received postmortem.drafted event");
        emailService.sendPostmortemDraftedEmail(event);
    }
}
