package com.sentinelrag.rag.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record RagQueryRequest(
    @NotBlank(message = "Query is required")
    String query,
    UUID teamId,
    UUID incidentId
) {}
