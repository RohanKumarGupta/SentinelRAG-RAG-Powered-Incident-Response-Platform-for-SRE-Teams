package com.sentinelrag.incident.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Full incident representation returned to API clients.
 *
 * @param id              incident UUID
 * @param teamId          owning team UUID
 * @param title           short title
 * @param description     longer description
 * @param severity        severity level name
 * @param status          current lifecycle status name
 * @param serviceTag      affected service identifier
 * @param declaredBy      user who declared the incident
 * @param declaredAt      declaration timestamp
 * @param resolvedAt      resolution timestamp (null until resolved)
 * @param timelineEvents  ordered list of timeline events
 */
public record IncidentResponse(
        UUID id,
        UUID teamId,
        String title,
        String description,
        String severity,
        String status,
        String serviceTag,
        UUID declaredBy,
        Instant declaredAt,
        Instant resolvedAt,
        List<TimelineEventDto> timelineEvents
) {
}
