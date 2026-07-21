package com.sentinelrag.rag.repository;

import com.sentinelrag.rag.dto.RetrievedChunk;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class ChunkSearchRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChunkSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Cosine similarity search against pgvector embeddings.
     * Returns top-K chunks for a given team, ordered by similarity.
     */
    public List<RetrievedChunk> findSimilarChunks(float[] queryEmbedding, UUID teamId, int topK) {
        String vectorStr = floatArrayToVectorString(queryEmbedding);
        return jdbcTemplate.query("""
            SELECT id, document_id, content, document_title, source_type, chunk_index,
                   1 - (embedding <=> ?::vector) AS similarity
            FROM chunks
            WHERE team_id = ?::uuid AND status = 'INDEXED' AND embedding IS NOT NULL
            ORDER BY embedding <=> ?::vector
            LIMIT ?
            """,
            (rs, rowNum) -> new RetrievedChunk(
                UUID.fromString(rs.getString("id")),
                UUID.fromString(rs.getString("document_id")),
                rs.getString("content"),
                rs.getString("document_title"),
                rs.getString("source_type"),
                rs.getInt("chunk_index"),
                rs.getDouble("similarity")
            ),
            vectorStr, teamId.toString(), vectorStr, topK
        );
    }

    /**
     * Full-text search using PostgreSQL tsvector/tsquery.
     * Provides keyword-based retrieval complementary to vector search.
     */
    public List<RetrievedChunk> fullTextSearch(String query, UUID teamId, int topK) {
        String tsQuery = query.trim().replaceAll("\\s+", " & ");
        return jdbcTemplate.query("""
            SELECT id, document_id, content, document_title, source_type, chunk_index,
                   ts_rank(content_tsv, to_tsquery('english', ?)) AS similarity
            FROM chunks
            WHERE team_id = ?::uuid AND status = 'INDEXED'
                  AND content_tsv @@ to_tsquery('english', ?)
            ORDER BY similarity DESC
            LIMIT ?
            """,
            (rs, rowNum) -> new RetrievedChunk(
                UUID.fromString(rs.getString("id")),
                UUID.fromString(rs.getString("document_id")),
                rs.getString("content"),
                rs.getString("document_title"),
                rs.getString("source_type"),
                rs.getInt("chunk_index"),
                rs.getDouble("similarity")
            ),
            tsQuery, teamId.toString(), tsQuery, topK
        );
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
