package com.sentinelrag.ingestion.service;

import com.sentinelrag.ingestion.dto.ChunkEvent;
import com.sentinelrag.ingestion.dto.DocumentResponse;
import com.sentinelrag.ingestion.dto.IngestionRequest;
import com.sentinelrag.ingestion.entity.*;
import com.sentinelrag.ingestion.kafka.DocumentIngestedProducer;
import com.sentinelrag.ingestion.repository.DocumentChunkRepository;
import com.sentinelrag.ingestion.repository.SourceDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

/**
 * Core ingestion service orchestrating the document processing pipeline:
 * parse → chunk → persist → publish to Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IngestionService {

    private static final int DEFAULT_MAX_TOKENS = 500;
    private static final int DEFAULT_OVERLAP = 100;

    private final DocumentParserService documentParserService;
    private final ChunkingService chunkingService;
    private final SourceDocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final DocumentIngestedProducer documentIngestedProducer;

    /**
     * Ingests a document from a multipart file upload.
     * Parses the file, chunks the text, persists chunks, and publishes events to Kafka.
     *
     * @param file     the uploaded file
     * @param metadata ingestion metadata (title, sourceType)
     * @param teamId   the owning team identifier
     * @return response containing the document details
     */
    @Transactional
    public DocumentResponse ingestDocument(MultipartFile file, IngestionRequest metadata, UUID teamId) {
        log.info("Starting document ingestion: title='{}', sourceType={}, teamId={}",
                metadata.title(), metadata.sourceType(), teamId);

        // Step 1: Parse file
        String text = documentParserService.extractText(file);

        // Step 2: Save source document
        SourceDocument document = createDocument(
                teamId, metadata, file.getOriginalFilename(), computeHash(text));
        document.setStatus(DocumentStatus.PROCESSING);
        document = documentRepository.save(document);
        log.info("Document saved: id={}, status=PROCESSING", document.getId());

        // Steps 3-7: Chunk, persist, publish
        return processAndPublishChunks(document, text);
    }

    /**
     * Ingests a document from raw text content (no file upload).
     *
     * @param rawText  the raw text content
     * @param metadata ingestion metadata (title, sourceType)
     * @param teamId   the owning team identifier
     * @return response containing the document details
     */
    @Transactional
    public DocumentResponse ingestRawText(String rawText, IngestionRequest metadata, UUID teamId) {
        log.info("Starting raw text ingestion: title='{}', sourceType={}, teamId={}",
                metadata.title(), metadata.sourceType(), teamId);

        // Step 1: Extract/validate text
        String text = documentParserService.extractText(rawText);

        // Step 2: Save source document
        SourceDocument document = createDocument(teamId, metadata, null, computeHash(text));
        document.setStatus(DocumentStatus.PROCESSING);
        document = documentRepository.save(document);
        log.info("Document saved: id={}, status=PROCESSING", document.getId());

        // Steps 3-7: Chunk, persist, publish
        return processAndPublishChunks(document, text);
    }

    /**
     * Retrieves all documents for a team, ordered by creation date descending.
     *
     * @param teamId the team identifier
     * @return list of document responses
     */
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocuments(UUID teamId) {
        return documentRepository.findByTeamIdOrderByCreatedAtDesc(teamId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Retrieves a single document by ID.
     *
     * @param id the document identifier
     * @return document response
     * @throws RuntimeException if document not found
     */
    @Transactional(readOnly = true)
    public DocumentResponse getDocument(UUID id) {
        SourceDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found: " + id));
        return toResponse(document);
    }

    // ────────────────────────────────────────────────────────────────
    // Private helpers
    // ────────────────────────────────────────────────────────────────

    private SourceDocument createDocument(UUID teamId, IngestionRequest metadata,
                                          String filename, String contentHash) {
        return SourceDocument.builder()
                .teamId(teamId)
                .title(metadata.title())
                .sourceType(SourceType.valueOf(metadata.sourceType().toUpperCase()))
                .originalFilename(filename)
                .contentHash(contentHash)
                .status(DocumentStatus.UPLOADED)
                .chunkCount(0)
                .build();
    }

    private DocumentResponse processAndPublishChunks(SourceDocument document, String text) {
        try {
            // Step 3: Chunk text
            List<String> chunks = chunkingService.chunkText(text, DEFAULT_MAX_TOKENS, DEFAULT_OVERLAP);
            log.info("Document {} chunked into {} chunks", document.getId(), chunks.size());

            // Step 4: Save chunks with status=PENDING
            List<DocumentChunk> savedChunks = new ArrayList<>();
            for (int i = 0; i < chunks.size(); i++) {
                String chunkContent = chunks.get(i);
                DocumentChunk chunk = DocumentChunk.builder()
                        .documentId(document.getId())
                        .content(chunkContent)
                        .chunkIndex(i)
                        .tokenCount(chunkingService.estimateTokenCount(chunkContent))
                        .status(ChunkStatus.PENDING)
                        .build();
                savedChunks.add(chunkRepository.save(chunk));
            }

            // Step 5: Update document with chunk count and status=CHUNKED
            document.setChunkCount(savedChunks.size());
            document.setStatus(DocumentStatus.CHUNKED);
            document = documentRepository.save(document);

            // Step 6 & 7: Publish each chunk to Kafka, update status to QUEUED
            for (DocumentChunk chunk : savedChunks) {
                ChunkEvent event = new ChunkEvent(
                        chunk.getId(),
                        document.getId(),
                        document.getTeamId(),
                        chunk.getContent(),
                        chunk.getChunkIndex(),
                        document.getTitle(),
                        document.getSourceType().name()
                );
                documentIngestedProducer.publishChunkIngested(event);
                chunk.setStatus(ChunkStatus.QUEUED);
                chunkRepository.save(chunk);
            }

            // Update document to COMPLETED
            document.setStatus(DocumentStatus.COMPLETED);
            document = documentRepository.save(document);

            log.info("Document ingestion completed: id={}, chunks={}", document.getId(), savedChunks.size());
            return toResponse(document);

        } catch (Exception e) {
            log.error("Failed to process document {}: {}", document.getId(), e.getMessage(), e);
            document.setStatus(DocumentStatus.FAILED);
            documentRepository.save(document);
            throw new RuntimeException("Document processing failed: " + e.getMessage(), e);
        }
    }

    private DocumentResponse toResponse(SourceDocument doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getTeamId(),
                doc.getTitle(),
                doc.getSourceType().name(),
                doc.getOriginalFilename(),
                doc.getContentHash(),
                doc.getStatus().name(),
                doc.getChunkCount(),
                doc.getCreatedAt()
        );
    }

    private String computeHash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            log.warn("SHA-256 not available, skipping content hash");
            return null;
        }
    }
}
