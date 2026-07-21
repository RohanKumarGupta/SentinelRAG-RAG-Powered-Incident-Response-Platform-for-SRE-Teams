package com.sentinelrag.rag.service;

import com.sentinelrag.rag.dto.RetrievedChunk;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PromptBuilderService {

    private static final String SYSTEM_TEMPLATE = """
            You are SentinelRAG Copilot, an AI assistant for incident response teams.
            
            CRITICAL RULES:
            1. Answer based ONLY on the provided context documents below.
            2. For each claim or recommendation, cite the source document by title in [square brackets].
            3. If the context is insufficient to answer the question, say "I don't have enough information in the knowledge base to answer this."
            4. Be concise, actionable, and focused on incident resolution.
            5. When suggesting steps, number them clearly.
            6. Prioritize recent and high-relevance information.
            """;

    /**
     * Builds a RAG prompt with system instructions, retrieved context chunks, and user query.
     */
    public String buildRagPrompt(String userQuery, List<RetrievedChunk> context, String incidentContext) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(SYSTEM_TEMPLATE).append("\n\n");

        // Add context documents
        prompt.append("=== CONTEXT DOCUMENTS ===\n\n");
        for (int i = 0; i < context.size(); i++) {
            RetrievedChunk chunk = context.get(i);
            prompt.append(String.format("[Source %d: %s (%s) | Relevance: %.2f]\n",
                    i + 1, chunk.documentTitle(), chunk.sourceType(), chunk.similarityScore()));
            prompt.append(chunk.content()).append("\n\n---\n\n");
        }

        // Add incident context if available
        if (incidentContext != null && !incidentContext.isBlank()) {
            prompt.append("=== CURRENT INCIDENT CONTEXT ===\n");
            prompt.append(incidentContext).append("\n\n---\n\n");
        }

        // Add user query
        prompt.append("=== USER QUERY ===\n");
        prompt.append(userQuery).append("\n");

        return prompt.toString();
    }
}
