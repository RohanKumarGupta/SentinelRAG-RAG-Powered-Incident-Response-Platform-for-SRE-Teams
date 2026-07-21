package com.sentinelrag.postmortem.kafka;

import com.sentinelrag.postmortem.dto.IncidentResolvedEvent;
import com.sentinelrag.postmortem.service.PostmortemDraftService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class IncidentResolvedConsumer {

    private static final Logger log = LoggerFactory.getLogger(IncidentResolvedConsumer.class);
    private final PostmortemDraftService postmortemDraftService;

    public IncidentResolvedConsumer(PostmortemDraftService postmortemDraftService) {
        this.postmortemDraftService = postmortemDraftService;
    }

    @KafkaListener(topics = "incident.resolved", groupId = "postmortem-group")
    public void consume(IncidentResolvedEvent event) {
        log.info("Received incident.resolved for incident {}", event.incidentId());
        try {
            postmortemDraftService.generateDraft(event);
        } catch (Exception e) {
            log.error("Failed to process incident.resolved for {}: {}", event.incidentId(), e.getMessage(), e);
        }
    }
}
