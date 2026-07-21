package com.sentinelrag.incident.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO projection for a timeline event.
 *
 * @param id         event UUID
 * @param incidentId parent incident UUID
 * @param authorId   author user UUID
 * @param authorName display name of author
 * @param content    event content
 * @param eventType  event type discriminator
 * @param createdAt  creation timestamp
 */
public record TimelineEventDto(
        UUID id,
        UUID incidentId,
        UUID authorId,
        String authorName,
        String content,
        String eventType,
        Instant createdAt
) {
}
