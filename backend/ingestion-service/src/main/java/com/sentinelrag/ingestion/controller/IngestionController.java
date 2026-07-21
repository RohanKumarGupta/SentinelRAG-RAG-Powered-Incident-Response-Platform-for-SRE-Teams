package com.sentinelrag.ingestion.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sentinelrag.ingestion.dto.DocumentResponse;
import com.sentinelrag.ingestion.dto.IngestionRequest;
import com.sentinelrag.ingestion.service.IngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for document ingestion operations.
 * Supports multipart file upload and raw text ingestion.
 */
@Slf4j
@RestController
@RequestMapping("/api/ingestion")
@RequiredArgsConstructor
public class IngestionController {

    private final IngestionService ingestionService;
    private final ObjectMapper objectMapper;

    /**
     * Ingests a document from a multipart file upload.
     * The metadata JSON must be provided as a separate part named "metadata".
     *
     * @param file     the uploaded file
     * @param metadata JSON string of {@link IngestionRequest}
     * @param teamId   team identifier from X-Team-Id header
     * @return the created document response
     */
    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> ingestDocument(
            @RequestPart("file") MultipartFile file,
            @RequestPart("metadata") String metadata,
            @RequestHeader("X-Team-Id") UUID teamId) {

        try {
            IngestionRequest request = objectMapper.readValue(metadata, IngestionRequest.class);

            log.info("POST /api/ingestion/documents - title='{}', teamId={}, file='{}'",
                    request.title(), teamId, file.getOriginalFilename());

            DocumentResponse response = ingestionService.ingestDocument(file, request, teamId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Document ingestion failed: {}", e.getMessage(), e);
            throw new RuntimeException("Document ingestion failed: " + e.getMessage(), e);
        }
    }

    /**
     * Ingests a document from raw text content.
     *
     * @param body   request body containing rawText and metadata fields
     * @param teamId team identifier from X-Team-Id header
     * @return the created document response
     */
    @PostMapping("/documents/text")
    public ResponseEntity<DocumentResponse> ingestRawText(
            @RequestBody Map<String, Object> body,
            @RequestHeader("X-Team-Id") UUID teamId) {

        String rawText = (String) body.get("rawText");
        if (rawText == null || rawText.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> metadataMap = (Map<String, Object>) body.get("metadata");
        IngestionRequest request = new IngestionRequest(
                (String) metadataMap.get("title"),
                (String) metadataMap.get("sourceType"),
                teamId
        );

        log.info("POST /api/ingestion/documents/text - title='{}', teamId={}",
                request.title(), teamId);

        DocumentResponse response = ingestionService.ingestRawText(rawText, request, teamId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lists all documents for a team.
     *
     * @param teamId the team identifier
     * @return list of document responses
     */
    @GetMapping("/documents")
    public ResponseEntity<List<DocumentResponse>> getDocuments(
            @RequestParam UUID teamId) {

        log.debug("GET /api/ingestion/documents - teamId={}", teamId);
        return ResponseEntity.ok(ingestionService.getDocuments(teamId));
    }

    /**
     * Retrieves a single document by ID.
     *
     * @param id the document identifier
     * @return document response
     */
    @GetMapping("/documents/{id}")
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable UUID id) {
        log.debug("GET /api/ingestion/documents/{}", id);
        return ResponseEntity.ok(ingestionService.getDocument(id));
    }
}
