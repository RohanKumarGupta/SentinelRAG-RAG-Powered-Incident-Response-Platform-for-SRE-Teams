package com.sentinelrag.incident.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO projection for a war-room chat message.
 *
 * @param id          message UUID
 * @param incidentId  parent incident UUID
 * @param senderId    sender user UUID
 * @param senderName  display name of sender
 * @param content     message content
 * @param messageType message type (CHAT, SYSTEM, etc.)
 * @param createdAt   creation timestamp
 */
public record WarRoomMessageDto(
        UUID id,
        UUID incidentId,
        UUID senderId,
        String senderName,
        String content,
        String messageType,
        Instant createdAt
) {
}
