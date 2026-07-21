package com.sentinelrag.rag.service;

import com.sentinelrag.rag.dto.RetrievedChunk;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RerankService {

    private static final int MAX_RESULTS = 5;

    /**
     * Reranks retrieved chunks using a heuristic combining similarity score and recency.
     * Formula: combinedScore = similarity * 0.7 + recencyBonus * 0.3
     * where recencyBonus is based on chunk index (higher index = more recent in document).
     */
    public List<RetrievedChunk> rerank(List<RetrievedChunk> chunks) {
        if (chunks.isEmpty()) return chunks;

        double maxIndex = chunks.stream()
                .mapToInt(RetrievedChunk::chunkIndex)
                .max().orElse(1);

        return chunks.stream()
                .sorted(Comparator.comparingDouble((RetrievedChunk chunk) -> {
                    double recencyBonus = maxIndex > 0 ? (double) chunk.chunkIndex() / maxIndex : 0.5;
                    return -(chunk.similarityScore() * 0.7 + recencyBonus * 0.3);
                }))
                .limit(MAX_RESULTS)
                .collect(Collectors.toList());
    }
}
