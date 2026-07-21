package com.sentinelrag.analytics.kafka;

import com.sentinelrag.analytics.entity.IncidentMetric;
import com.sentinelrag.analytics.repository.IncidentMetricRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class IncidentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(IncidentEventConsumer.class);
    private final IncidentMetricRepository metricRepository;

    public IncidentEventConsumer(IncidentMetricRepository metricRepository) {
        this.metricRepository = metricRepository;
    }

    @KafkaListener(topics = {"incident.declared", "incident.resolved"}, groupId = "analytics-group")
    public void consume(Map<String, Object> event) {
        try {
            String status = (String) event.get("status");
            UUID incidentId = UUID.fromString((String) event.get("incidentId"));
            UUID teamId = UUID.fromString((String) event.get("teamId"));

            if ("DECLARED".equals(status)) {
                if (metricRepository.findByIncidentId(incidentId).isEmpty()) {
                    IncidentMetric metric = new IncidentMetric();
                    metric.setIncidentId(incidentId);
                    metric.setTeamId(teamId);
                    metric.setServiceTag((String) event.get("serviceTag"));
                    metric.setSeverity((String) event.get("severity"));
                    metric.setDeclaredAt(Instant.now());
                    metricRepository.save(metric);
                    log.info("Created metric for declared incident {}", incidentId);
                }
            } else if ("RESOLVED".equals(status)) {
                metricRepository.findByIncidentId(incidentId).ifPresent(metric -> {
                    metric.setResolvedAt(Instant.now());
                    if (metric.getDeclaredAt() != null) {
                        long minutes = Duration.between(metric.getDeclaredAt(), metric.getResolvedAt()).toMinutes();
                        metric.setTimeToResolveMinutes(minutes);
                    }
                    metricRepository.save(metric);
                    log.info("Updated metric for resolved incident {}, TTR: {} min",
                            incidentId, metric.getTimeToResolveMinutes());
                });
            }
        } catch (Exception e) {
            log.error("Failed to process incident event: {}", e.getMessage(), e);
        }
    }
}
