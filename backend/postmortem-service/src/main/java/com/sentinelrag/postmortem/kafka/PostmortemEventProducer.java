package com.sentinelrag.postmortem.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class PostmortemEventProducer {

    private static final Logger log = LoggerFactory.getLogger(PostmortemEventProducer.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PostmortemEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPostmortemDrafted(UUID postmortemId, UUID incidentId, UUID teamId) {
        kafkaTemplate.send("postmortem.drafted", incidentId.toString(),
                Map.of("postmortemId", postmortemId.toString(),
                       "incidentId", incidentId.toString(),
                       "teamId", teamId.toString()));
        log.info("Published postmortem.drafted for incident {}", incidentId);
    }
}
