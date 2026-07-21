package com.sentinelrag.embedding.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ChunkRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChunkRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Upsert a source document record. If it already exists by ID, do nothing.
     */
    public void upsertSourceDocument(UUID documentId, UUID teamId, String title, String sourceType) {
        jdbcTemplate.update("""
            INSERT INTO source_documents (id, team_id, title, source_type)
            VALUES (?::uuid, ?::uuid, ?, ?)
            ON CONFLICT (id) DO NOTHING
            """, documentId.toString(), teamId.toString(), title, sourceType);
    }

    /**
     * Insert a chunk record if it doesn't exist.
     */
    public void upsertChunk(UUID chunkId, UUID documentId, UUID teamId, String content,
                            String documentTitle, String sourceType, int chunkIndex) {
        jdbcTemplate.update("""
            INSERT INTO chunks (id, document_id, team_id, content, document_title, source_type, chunk_index, status)
            VALUES (?::uuid, ?::uuid, ?::uuid, ?, ?, ?, ?, 'PENDING')
            ON CONFLICT (id) DO NOTHING
            """, chunkId.toString(), documentId.toString(), teamId.toString(),
                content, documentTitle, sourceType, chunkIndex);
    }

    /**
     * Update the embedding vector and status of a chunk.
     */
    public void updateEmbedding(UUID chunkId, float[] embedding, String status) {
        String vectorStr = floatArrayToVectorString(embedding);
        jdbcTemplate.update("""
            UPDATE chunks SET embedding = ?::vector, status = ? WHERE id = ?::uuid
            """, vectorStr, status, chunkId.toString());
    }

    /**
     * Mark a chunk as failed.
     */
    public void markFailed(UUID chunkId) {
        jdbcTemplate.update("UPDATE chunks SET status = 'FAILED' WHERE id = ?::uuid", chunkId.toString());
    }

    private String floatArrayToVectorString(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(embedding[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
