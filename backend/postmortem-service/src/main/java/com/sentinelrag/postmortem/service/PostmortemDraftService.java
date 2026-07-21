package com.sentinelrag.postmortem.service;

import com.sentinelrag.postmortem.dto.*;
import com.sentinelrag.postmortem.entity.Postmortem;
import com.sentinelrag.postmortem.entity.PostmortemStatus;
import com.sentinelrag.postmortem.kafka.PostmortemEventProducer;
import com.sentinelrag.postmortem.repository.PostmortemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PostmortemDraftService {

    private static final Logger log = LoggerFactory.getLogger(PostmortemDraftService.class);

    private final PostmortemRepository postmortemRepository;
    private final PostmortemEventProducer eventProducer;
    private final WebClient webClient;

    public PostmortemDraftService(PostmortemRepository postmortemRepository,
                                  PostmortemEventProducer eventProducer,
                                  @Value("${rag.query-service-url:http://rag-query-service:8085}") String ragUrl) {
        this.postmortemRepository = postmortemRepository;
        this.eventProducer = eventProducer;
        this.webClient = WebClient.builder().baseUrl(ragUrl).build();
    }

    /**
     * Generates a postmortem draft using RAG when an incident is resolved.
     */
    public void generateDraft(IncidentResolvedEvent event) {
        // Check if postmortem already exists
        if (postmortemRepository.findByIncidentId(event.incidentId()).isPresent()) {
            log.info("Postmortem already exists for incident {}", event.incidentId());
            return;
        }

        log.info("Generating postmortem draft for incident {}: {}", event.incidentId(), event.title());

        String ragPrompt = String.format("""
                Generate a detailed postmortem for the following incident:
                - Title: %s
                - Severity: %s
                - Service: %s
                - Declared: %s
                - Resolved: %s
                
                Please provide:
                1. SUMMARY: A concise summary of what happened
                2. TIMELINE: Key events in chronological order
                3. ROOT CAUSE: The most likely root cause hypothesis
                4. CONTRIBUTING FACTORS: What made this incident worse
                5. ACTION ITEMS: Specific follow-up tasks to prevent recurrence
                6. LESSONS LEARNED: Key takeaways for the team
                
                Base your analysis on similar past incidents from our knowledge base.
                """, event.title(), event.severity(), event.serviceTag(),
                event.declaredAt(), event.resolvedAt());

        Postmortem postmortem = new Postmortem();
        postmortem.setIncidentId(event.incidentId());
        postmortem.setTeamId(event.teamId());
        postmortem.setIncidentTitle(event.title());
        postmortem.setStatus(PostmortemStatus.DRAFT);
        postmortem.setGeneratedBy("AI");

        try {
            // Call RAG query service
            StringBuilder response = new StringBuilder();
            webClient.post()
                    .uri("/api/rag/query")
                    .header("X-Team-Id", event.teamId().toString())
                    .bodyValue(new RagQueryBody(ragPrompt, event.teamId(), null))
                    .retrieve()
                    .bodyToFlux(String.class)
                    .filter(line -> line.contains("data: ") && line.contains("event: token"))
                    .map(line -> line.replace("event: token\ndata: ", "").replace("\n\n", ""))
                    .doOnNext(response::append)
                    .blockLast();

            String fullResponse = response.toString();
            parseSectionsIntoPostmortem(postmortem, fullResponse);

        } catch (Exception e) {
            log.error("RAG draft generation failed for incident {}: {}", event.incidentId(), e.getMessage());
            postmortem.setSummary("Auto-generation failed. Please write the postmortem manually.\n\nError: " + e.getMessage());
            postmortem.setRootCause("To be determined");
            postmortem.setActionItems("1. Investigate the root cause\n2. Document findings\n3. Implement preventive measures");
        }

        postmortem = postmortemRepository.save(postmortem);
        eventProducer.publishPostmortemDrafted(postmortem.getId(), event.incidentId(), event.teamId());
        log.info("Postmortem draft saved for incident {}", event.incidentId());
    }

    private void parseSectionsIntoPostmortem(Postmortem postmortem, String text) {
        postmortem.setSummary(extractSection(text, "SUMMARY", "TIMELINE"));
        postmortem.setTimelineSummary(extractSection(text, "TIMELINE", "ROOT CAUSE"));
        postmortem.setRootCause(extractSection(text, "ROOT CAUSE", "CONTRIBUTING FACTORS"));
        postmortem.setContributingFactors(extractSection(text, "CONTRIBUTING FACTORS", "ACTION ITEMS"));
        postmortem.setActionItems(extractSection(text, "ACTION ITEMS", "LESSONS LEARNED"));
        postmortem.setLessonsLearned(extractSection(text, "LESSONS LEARNED", null));

        // Fallback: if parsing failed, put everything in summary
        if (postmortem.getSummary() == null || postmortem.getSummary().isBlank()) {
            postmortem.setSummary(text);
        }
    }

    private String extractSection(String text, String sectionName, String nextSection) {
        String upper = text.toUpperCase();
        int start = upper.indexOf(sectionName);
        if (start == -1) return "";
        start = text.indexOf('\n', start);
        if (start == -1) start = text.indexOf(':', upper.indexOf(sectionName)) + 1;
        if (start == -1) return "";

        int end = nextSection != null ? upper.indexOf(nextSection, start) : -1;
        if (end == -1) end = text.length();

        return text.substring(start, end).trim()
                .replaceFirst("^[:\\s]+", "").trim();
    }

    public PostmortemResponse getByIncidentId(UUID incidentId) {
        return postmortemRepository.findByIncidentId(incidentId)
                .map(this::toResponse)
                .orElse(null);
    }

    public PostmortemResponse getById(UUID id) {
        return postmortemRepository.findById(id).map(this::toResponse).orElse(null);
    }

    public List<PostmortemResponse> listByTeam(UUID teamId) {
        return postmortemRepository.findByTeamIdOrderByCreatedAtDesc(teamId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PostmortemResponse update(UUID id, UpdatePostmortemRequest request) {
        Postmortem pm = postmortemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Postmortem not found"));
        if (pm.getStatus() == PostmortemStatus.APPROVED) {
            throw new RuntimeException("Cannot edit an approved postmortem");
        }
        if (request.summary() != null) pm.setSummary(request.summary());
        if (request.timelineSummary() != null) pm.setTimelineSummary(request.timelineSummary());
        if (request.rootCause() != null) pm.setRootCause(request.rootCause());
        if (request.contributingFactors() != null) pm.setContributingFactors(request.contributingFactors());
        if (request.actionItems() != null) pm.setActionItems(request.actionItems());
        if (request.lessonsLearned() != null) pm.setLessonsLearned(request.lessonsLearned());
        pm.setStatus(PostmortemStatus.REVIEW);
        return toResponse(postmortemRepository.save(pm));
    }

    public PostmortemResponse approve(UUID id, UUID approverId) {
        Postmortem pm = postmortemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Postmortem not found"));
        pm.setStatus(PostmortemStatus.APPROVED);
        pm.setApprovedBy(approverId);
        pm.setApprovedAt(Instant.now());
        return toResponse(postmortemRepository.save(pm));
    }

    private PostmortemResponse toResponse(Postmortem pm) {
        return new PostmortemResponse(
                pm.getId(), pm.getIncidentId(), pm.getTeamId(), pm.getIncidentTitle(),
                pm.getSummary(), pm.getTimelineSummary(), pm.getRootCause(),
                pm.getContributingFactors(), pm.getActionItems(), pm.getLessonsLearned(),
                pm.getStatus().name(), pm.getGeneratedBy(), pm.getApprovedBy(),
                pm.getApprovedAt(), pm.getCreatedAt(), pm.getUpdatedAt()
        );
    }

    private record RagQueryBody(String query, UUID teamId, UUID incidentId) {}
}
