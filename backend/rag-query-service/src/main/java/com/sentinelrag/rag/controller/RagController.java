package com.sentinelrag.rag.controller;

import com.sentinelrag.rag.dto.RagQueryRequest;
import com.sentinelrag.rag.service.RagOrchestratorService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagOrchestratorService ragOrchestratorService;

    public RagController(RagOrchestratorService ragOrchestratorService) {
        this.ragOrchestratorService = ragOrchestratorService;
    }

    /**
     * SSE streaming endpoint for RAG queries.
     * Streams tokens one by one, then emits citations and a done event.
     * Event types: token, citations, done, error
     */
    @PostMapping(value = "/query", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> query(@Valid @RequestBody RagQueryRequest request,
                               @RequestHeader(value = "X-Team-Id", required = false) String teamIdHeader) {
        UUID teamId = request.teamId();
        if (teamIdHeader != null && !teamIdHeader.isBlank()) {
            teamId = UUID.fromString(teamIdHeader);
        }
        RagQueryRequest enriched = new RagQueryRequest(request.query(), teamId, request.incidentId());
        return ragOrchestratorService.streamRagResponse(enriched);
    }
}
