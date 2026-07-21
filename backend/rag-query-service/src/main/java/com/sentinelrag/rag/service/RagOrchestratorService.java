package com.sentinelrag.rag.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sentinelrag.rag.dto.CitationDto;
import com.sentinelrag.rag.dto.RagQueryRequest;
import com.sentinelrag.rag.dto.RetrievedChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagOrchestratorService {

    private static final Logger log = LoggerFactory.getLogger(RagOrchestratorService.class);

    private final EmbeddingModel embeddingModel;
    private final RetrievalService retrievalService;
    private final RerankService rerankService;
    private final PromptBuilderService promptBuilderService;
    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public RagOrchestratorService(EmbeddingModel embeddingModel,
                                   RetrievalService retrievalService,
                                   RerankService rerankService,
                                   PromptBuilderService promptBuilderService,
                                   ChatClient.Builder chatClientBuilder,
                                   ObjectMapper objectMapper) {
        this.embeddingModel = embeddingModel;
        this.retrievalService = retrievalService;
        this.rerankService = rerankService;
        this.promptBuilderService = promptBuilderService;
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    /**
     * Orchestrates the full RAG pipeline:
     * 1. Embed the query
     * 2. Hybrid retrieval (vector + FTS)
     * 3. Rerank
     * 4. Build prompt
     * 5. Stream LLM response token-by-token
     * 6. Emit citations at the end
     */
    public Flux<String> streamRagResponse(RagQueryRequest request) {
        return Flux.defer(() -> {
            try {
                log.info("RAG query from team {}: {}", request.teamId(),
                        request.query().substring(0, Math.min(80, request.query().length())));

                // 1. Embed the query
                EmbeddingResponse embeddingResponse = embeddingModel.call(
                        new EmbeddingRequest(List.of(request.query()), null));
                float[] queryEmbedding = embeddingResponse.getResult().getOutput();

                // 2. Hybrid retrieval
                List<RetrievedChunk> retrieved = retrievalService.hybridRetrieve(
                        request.query(), request.teamId(), queryEmbedding);

                if (retrieved.isEmpty()) {
                    return Flux.just(
                        formatSseEvent("token", "I don't have enough information in the knowledge base to answer this query. Please upload relevant runbooks or postmortems first."),
                        formatSseEvent("citations", "[]"),
                        formatSseEvent("done", "")
                    );
                }

                // 3. Rerank
                List<RetrievedChunk> reranked = rerankService.rerank(retrieved);

                // 4. Build prompt
                String prompt = promptBuilderService.buildRagPrompt(
                        request.query(), reranked, null);

                // 5. Build citations
                List<CitationDto> citations = reranked.stream()
                        .map(chunk -> new CitationDto(
                                chunk.documentId(),
                                chunk.documentTitle(),
                                chunk.sourceType(),
                                chunk.content().substring(0, Math.min(200, chunk.content().length())),
                                chunk.similarityScore()))
                        .collect(Collectors.toList());

                String citationsJson;
                try {
                    citationsJson = objectMapper.writeValueAsString(citations);
                } catch (JsonProcessingException e) {
                    citationsJson = "[]";
                }

                // 6. Stream LLM response
                String finalCitationsJson = citationsJson;
                Flux<String> tokenStream = chatClient.prompt(new Prompt(prompt))
                        .stream()
                        .content()
                        .map(token -> formatSseEvent("token", token))
                        .onErrorResume(e -> {
                            log.error("LLM streaming error: {}", e.getMessage());
                            return Flux.just(formatSseEvent("error", "LLM streaming failed: " + e.getMessage()));
                        });

                Flux<String> citationEvent = Flux.just(
                        formatSseEvent("citations", finalCitationsJson),
                        formatSseEvent("done", ""));

                return Flux.concat(tokenStream, citationEvent);

            } catch (Exception e) {
                log.error("RAG pipeline error: {}", e.getMessage(), e);
                return Flux.just(
                    formatSseEvent("error", "RAG pipeline failed: " + e.getMessage()),
                    formatSseEvent("done", "")
                );
            }
        });
    }

    private String formatSseEvent(String event, String data) {
        return "event: " + event + "\ndata: " + data.replace("\n", "\ndata: ") + "\n\n";
    }
}
