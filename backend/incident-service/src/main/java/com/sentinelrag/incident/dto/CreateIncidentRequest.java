package com.sentinelrag.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for declaring a new incident.
 *
 * @param title       short title (required)
 * @param description optional longer description
 * @param severity    severity level as string — must match {@code IncidentSeverity} enum
 * @param serviceTag  affected service identifier (required)
 */
public record CreateIncidentRequest(
        @NotBlank(message = "Title is required")
        String title,

        String description,

        @NotNull(message = "Severity is required")
        String severity,

        @NotBlank(message = "Service tag is required")
        String serviceTag
) {
}
