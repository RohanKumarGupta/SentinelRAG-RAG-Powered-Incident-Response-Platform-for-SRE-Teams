package com.sentinelrag.rag.dto;

import java.util.UUID;

public record RetrievedChunk(
    UUID id,
    UUID documentId,
    String content,
    String documentTitle,
    String sourceType,
    int chunkIndex,
    double similarityScore
) {}
