package com.sentinelrag.embedding.service;

import com.sentinelrag.embedding.dto.ChunkEmbeddedEvent;
import com.sentinelrag.embedding.dto.ChunkEvent;
import com.sentinelrag.embedding.kafka.ChunkEmbeddedProducer;
import com.sentinelrag.embedding.repository.ChunkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    private final EmbeddingModel embeddingModel;
    private final ChunkRepository chunkRepository;
    private final ChunkEmbeddedProducer chunkEmbeddedProducer;

    public EmbeddingService(EmbeddingModel embeddingModel, ChunkRepository chunkRepository,
                            ChunkEmbeddedProducer chunkEmbeddedProducer) {
        this.embeddingModel = embeddingModel;
        this.chunkRepository = chunkRepository;
        this.chunkEmbeddedProducer = chunkEmbeddedProducer;
    }

    /**
     * Embeds a chunk of text and stores the vector in pgvector.
     * Steps:
     * 1. Ensure source document exists (upsert)
     * 2. Create chunk row if not exists
     * 3. Call embedding model
     * 4. Store embedding vector
     * 5. Publish chunk.embedded event
     */
    public void embedAndStore(ChunkEvent event) {
        try {
            log.info("Processing chunk {} from document {}", event.chunkId(), event.documentId());

            // Upsert source document
            chunkRepository.upsertSourceDocument(
                    event.documentId(), event.teamId(),
                    event.documentTitle(), event.sourceType());

            // Upsert chunk
            chunkRepository.upsertChunk(
                    event.chunkId(), event.documentId(), event.teamId(),
                    event.content(), event.documentTitle(), event.sourceType(),
                    event.chunkIndex());

            // Generate embedding
            EmbeddingResponse response = embeddingModel.call(
                    new org.springframework.ai.embedding.EmbeddingRequest(
                            List.of(event.content()), null));

            float[] embedding = response.getResult().getOutput();

            // Store embedding
            chunkRepository.updateEmbedding(event.chunkId(), embedding, "INDEXED");

            // Publish success event
            chunkEmbeddedProducer.publishChunkEmbedded(
                    new ChunkEmbeddedEvent(event.chunkId(), event.documentId(), event.teamId()));

            log.info("Successfully embedded chunk {} ({} dimensions)",
                    event.chunkId(), embedding.length);

        } catch (Exception e) {
            log.error("Failed to embed chunk {}: {}", event.chunkId(), e.getMessage(), e);
            try {
                chunkRepository.markFailed(event.chunkId());
            } catch (Exception ex) {
                log.error("Failed to mark chunk {} as FAILED", event.chunkId(), ex);
            }
        }
    }
}
