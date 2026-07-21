package com.sentinelrag.ingestion.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

/**
 * Request DTO carrying metadata for document ingestion.
 *
 * @param title      the document title (required)
 * @param sourceType the type of source document, e.g. RUNBOOK, POSTMORTEM (required)
 * @param teamId     the team this document belongs to
 */
public record IngestionRequest(
        @NotBlank(message = "Title is required")
        String title,

        @NotBlank(message = "Source type is required")
        String sourceType,

        UUID teamId
) {
}
