package com.sentinelrag.ingestion.entity;

/**
 * Lifecycle status of an individual document chunk.
 */
public enum ChunkStatus {
    /** Chunk has been created but not yet sent to Kafka. */
    PENDING,
    /** Chunk event has been published to Kafka. */
    QUEUED,
    /** Chunk has been embedded and indexed in the vector store. */
    INDEXED,
    /** An error occurred during processing. */
    FAILED
}
