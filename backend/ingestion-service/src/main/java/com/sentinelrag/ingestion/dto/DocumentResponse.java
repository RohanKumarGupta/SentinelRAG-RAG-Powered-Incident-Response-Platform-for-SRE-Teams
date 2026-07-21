package com.sentinelrag.ingestion.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO representing a source document and its processing state.
 *
 * @param id               the document unique identifier
 * @param teamId           the owning team identifier
 * @param title            the document title
 * @param sourceType       the type of source (RUNBOOK, POSTMORTEM, etc.)
 * @param originalFilename the original uploaded filename
 * @param contentHash      SHA-256 hash of the document content
 * @param status           current processing status
 * @param chunkCount       number of chunks produced
 * @param createdAt        timestamp of creation
 */
public record DocumentResponse(
        UUID id,
        UUID teamId,
        String title,
        String sourceType,
        String originalFilename,
        String contentHash,
        String status,
        int chunkCount,
        LocalDateTime createdAt
) {
}
