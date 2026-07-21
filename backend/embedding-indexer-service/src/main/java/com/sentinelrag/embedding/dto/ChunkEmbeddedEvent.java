package com.sentinelrag.embedding.dto;

import java.util.UUID;

public record ChunkEmbeddedEvent(
    UUID chunkId,
    UUID documentId,
    UUID teamId
) {}
