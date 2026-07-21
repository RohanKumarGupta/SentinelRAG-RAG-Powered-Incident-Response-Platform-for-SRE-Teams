package com.sentinelrag.ingestion.entity;

/**
 * Lifecycle status of a document through the ingestion pipeline.
 */
public enum DocumentStatus {
    /** Document has been uploaded but not yet processed. */
    UPLOADED,
    /** Document is currently being parsed and chunked. */
    PROCESSING,
    /** Document has been split into chunks. */
    CHUNKED,
    /** All chunks have been published to Kafka. */
    COMPLETED,
    /** An error occurred during processing. */
    FAILED
}
