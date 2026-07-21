package com.sentinelrag.incident.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for transitioning an incident's status.
 *
 * @param status target status as string — must match {@code IncidentStatus} enum
 */
public record UpdateStatusRequest(
        @NotBlank(message = "Status is required")
        String status
) {
}
