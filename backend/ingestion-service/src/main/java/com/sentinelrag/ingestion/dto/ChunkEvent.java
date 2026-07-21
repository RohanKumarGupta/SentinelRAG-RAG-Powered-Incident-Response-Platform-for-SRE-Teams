package com.sentinelrag.ingestion.dto;

import java.util.UUID;

/**
 * Kafka event representing a document chunk ready for embedding.
 *
 * @param chunkId       unique identifier for this chunk
 * @param documentId    the parent document identifier
 * @param teamId        the owning team identifier
 * @param content       the text content of the chunk
 * @param chunkIndex    zero-based index of this chunk within the document
 * @param documentTitle title of the parent document
 * @param sourceType    source type of the parent document
 */
public record ChunkEvent(
        UUID chunkId,
        UUID documentId,
        UUID teamId,
        String content,
        int chunkIndex,
        String documentTitle,
        String sourceType
) {
}
