package com.sentinelrag.notification.controller;

import com.sentinelrag.notification.service.EmailService;
import com.sentinelrag.notification.service.WebhookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;
    private final WebhookService webhookService;

    public NotificationController(EmailService emailService, WebhookService webhookService) {
        this.emailService = emailService;
        this.webhookService = webhookService;
    }

    @PostMapping("/test")
    public ResponseEntity<Map<String, Object>> test() {
        boolean emailOk = emailService.sendTestEmail();
        webhookService.sendWebhook("test", Map.of("message", "Test notification"));
        return ResponseEntity.ok(Map.of(
                "emailSent", emailOk,
                "webhookSent", true,
                "message", "Test notifications dispatched"
        ));
    }
}
