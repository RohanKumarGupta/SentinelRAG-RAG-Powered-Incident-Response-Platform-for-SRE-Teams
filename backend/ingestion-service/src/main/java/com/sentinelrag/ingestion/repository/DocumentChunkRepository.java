package com.sentinelrag.ingestion.repository;

import com.sentinelrag.ingestion.entity.ChunkStatus;
import com.sentinelrag.ingestion.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link DocumentChunk} persistence operations.
 */
@Repository
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, UUID> {

    /**
     * Finds all chunks belonging to a document.
     *
     * @param documentId the document identifier
     * @return list of chunks
     */
    List<DocumentChunk> findByDocumentId(UUID documentId);

    /**
     * Counts chunks for a document with a given status.
     *
     * @param documentId the document identifier
     * @param status     the chunk status to filter by
     * @return count of matching chunks
     */
    long countByDocumentIdAndStatus(UUID documentId, ChunkStatus status);
}
