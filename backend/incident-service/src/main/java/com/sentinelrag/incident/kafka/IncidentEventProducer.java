package com.sentinelrag.incident.kafka;

import com.sentinelrag.incident.entity.Incident;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes incident lifecycle events to Kafka topics so that
 * downstream services (notifications, analytics, RAG) can react.
 */
@Component
public class IncidentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(IncidentEventProducer.class);

    private static final String TOPIC_DECLARED = "incident.declared";
    private static final String TOPIC_UPDATED  = "incident.updated";
    private static final String TOPIC_RESOLVED = "incident.resolved";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public IncidentEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publishes an {@code incident.declared} event.
     *
     * @param incident the newly declared incident
     */
    public void publishIncidentDeclared(Incident incident) {
        IncidentEvent event = IncidentEvent.from(incident);
        log.info("Publishing incident.declared for incident={}", incident.getId());
        kafkaTemplate.send(TOPIC_DECLARED, incident.getId().toString(), event);
    }

    /**
     * Publishes an {@code incident.updated} event (status change, etc.).
     *
     * @param incident the updated incident
     */
    public void publishIncidentUpdated(Incident incident) {
        IncidentEvent event = IncidentEvent.from(incident);
        log.info("Publishing incident.updated for incident={}", incident.getId());
        kafkaTemplate.send(TOPIC_UPDATED, incident.getId().toString(), event);
    }

    /**
     * Publishes an {@code incident.resolved} event.
     *
     * @param incident the resolved incident
     */
    public void publishIncidentResolved(Incident incident) {
        IncidentEvent event = IncidentEvent.from(incident);
        log.info("Publishing incident.resolved for incident={}", incident.getId());
        kafkaTemplate.send(TOPIC_RESOLVED, incident.getId().toString(), event);
    }
}
