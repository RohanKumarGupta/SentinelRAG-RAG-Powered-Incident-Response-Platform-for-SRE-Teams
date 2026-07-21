package com.sentinelrag.rag.service;

import com.sentinelrag.rag.dto.RetrievedChunk;
import com.sentinelrag.rag.repository.ChunkSearchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private static final Logger log = LoggerFactory.getLogger(RetrievalService.class);
    private static final int TOP_K = 8;

    private final ChunkSearchRepository chunkSearchRepository;

    public RetrievalService(ChunkSearchRepository chunkSearchRepository) {
        this.chunkSearchRepository = chunkSearchRepository;
    }

    /**
     * Performs hybrid retrieval combining vector similarity and full-text search.
     * Results are merged and deduplicated by chunk ID.
     */
    public List<RetrievedChunk> hybridRetrieve(String query, UUID teamId, float[] queryEmbedding) {
        log.info("Running hybrid retrieval for team {} with query: {}", teamId, query.substring(0, Math.min(50, query.length())));

        // Vector similarity search
        List<RetrievedChunk> vectorResults = chunkSearchRepository.findSimilarChunks(queryEmbedding, teamId, TOP_K);
        log.info("Vector search returned {} results", vectorResults.size());

        // Full-text search
        List<RetrievedChunk> ftsResults;
        try {
            ftsResults = chunkSearchRepository.fullTextSearch(query, teamId, TOP_K);
            log.info("Full-text search returned {} results", ftsResults.size());
        } catch (Exception e) {
            log.warn("Full-text search failed, using vector results only: {}", e.getMessage());
            ftsResults = List.of();
        }

        // Merge and deduplicate
        Map<UUID, RetrievedChunk> merged = new LinkedHashMap<>();
        for (RetrievedChunk chunk : vectorResults) {
            merged.put(chunk.id(), chunk);
        }
        for (RetrievedChunk chunk : ftsResults) {
            merged.putIfAbsent(chunk.id(), chunk);
        }

        List<RetrievedChunk> result = new ArrayList<>(merged.values());
        log.info("Hybrid retrieval returned {} merged results", result.size());
        return result;
    }
}
