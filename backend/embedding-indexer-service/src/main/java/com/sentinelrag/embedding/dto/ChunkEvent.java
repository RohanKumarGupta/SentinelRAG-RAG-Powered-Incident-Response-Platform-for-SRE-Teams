package com.sentinelrag.embedding.dto;

import java.util.UUID;

public record ChunkEvent(
    UUID chunkId,
    UUID documentId,
    UUID teamId,
    String content,
    int chunkIndex,
    String documentTitle,
    String sourceType
) {}
