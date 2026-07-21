package com.sentinelrag.incident.kafka;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable event payload published to Kafka topics whenever an
 * incident's lifecycle state changes.
 *
 * @param incidentId unique incident identifier
 * @param teamId     owning team
 * @param title      incident title
 * @param severity   severity level name
 * @param status     current lifecycle status name
 * @param serviceTag affected service identifier
 * @param timestamp  time of the event
 */
public record IncidentEvent(
        UUID incidentId,
        UUID teamId,
        String title,
        String severity,
        String status,
        String serviceTag,
        Instant timestamp
) {
    /**
     * Factory helper that builds an event from an Incident entity.
     */
    public static IncidentEvent from(com.sentinelrag.incident.entity.Incident incident) {
        return new IncidentEvent(
                incident.getId(),
                incident.getTeamId(),
                incident.getTitle(),
                incident.getSeverity().name(),
                incident.getStatus().name(),
                incident.getServiceTag(),
                Instant.now()
        );
    }
}
