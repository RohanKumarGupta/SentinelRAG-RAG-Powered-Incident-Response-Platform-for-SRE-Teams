package com.sentinelrag.postmortem.dto;

import java.time.Instant;
import java.util.UUID;

public record PostmortemResponse(
    UUID id,
    UUID incidentId,
    UUID teamId,
    String incidentTitle,
    String summary,
    String timelineSummary,
    String rootCause,
    String contributingFactors,
    String actionItems,
    String lessonsLearned,
    String status,
    String generatedBy,
    UUID approvedBy,
    Instant approvedAt,
    Instant createdAt,
    Instant updatedAt
) {}
