package com.sentinelrag.rag.dto;

import java.util.UUID;

public record CitationDto(
    UUID documentId,
    String title,
    String sourceType,
    String snippet,
    double similarityScore
) {}
