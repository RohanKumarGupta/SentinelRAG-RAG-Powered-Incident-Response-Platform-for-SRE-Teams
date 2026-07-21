package com.sentinelrag.postmortem.dto;

import java.time.Instant;
import java.util.UUID;

public record IncidentResolvedEvent(
    UUID incidentId,
    UUID teamId,
    String title,
    String severity,
    String status,
    String serviceTag,
    Instant declaredAt,
    Instant resolvedAt
) {}
