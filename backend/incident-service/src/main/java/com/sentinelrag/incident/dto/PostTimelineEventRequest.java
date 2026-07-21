package com.sentinelrag.incident.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for adding an entry to an incident's timeline.
 *
 * @param content   free-text content (required)
 * @param eventType event type discriminator — defaults to {@code UPDATE} if null
 */
public record PostTimelineEventRequest(
        @NotBlank(message = "Content is required")
        String content,

        String eventType
) {
    /**
     * Returns the event type, defaulting to {@code "UPDATE"} when not specified.
     */
    public String effectiveEventType() {
        return eventType != null && !eventType.isBlank() ? eventType : "UPDATE";
    }
}
