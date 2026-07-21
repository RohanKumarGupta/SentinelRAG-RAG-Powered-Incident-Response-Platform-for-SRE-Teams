package com.sentinelrag.analytics.service;

import com.sentinelrag.analytics.entity.KnowledgeGapScore;
import com.sentinelrag.analytics.repository.IncidentMetricRepository;
import com.sentinelrag.analytics.repository.KnowledgeGapScoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class KnowledgeGapService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeGapService.class);
    private final IncidentMetricRepository metricRepository;
    private final KnowledgeGapScoreRepository gapRepository;

    public KnowledgeGapService(IncidentMetricRepository metricRepository,
                                KnowledgeGapScoreRepository gapRepository) {
        this.metricRepository = metricRepository;
        this.gapRepository = gapRepository;
    }

    /**
     * Calculate knowledge gap scores for a team.
     * Gap Score = incidentCount / (documentCount + 1)
     * Higher score = more incidents, fewer docs = bigger gap.
     */
    public Map<String, Object> calculateGaps(UUID teamId) {
        log.info("Calculating knowledge gaps for team {}", teamId);

        List<Object[]> incidentCounts = metricRepository.countByServiceTag(teamId);
        List<Map<String, Object>> gaps = new ArrayList<>();

        for (Object[] row : incidentCounts) {
            String serviceTag = row[0] != null ? (String) row[0] : "unknown";
            long incidentCount = ((Number) row[1]).longValue();

            // Find or create gap score
            KnowledgeGapScore gapScore = gapRepository
                    .findByTeamIdAndServiceTag(teamId, serviceTag)
                    .orElseGet(() -> {
                        KnowledgeGapScore gs = new KnowledgeGapScore();
                        gs.setTeamId(teamId);
                        gs.setServiceTag(serviceTag);
                        return gs;
                    });

            gapScore.setIncidentCount((int) incidentCount);
            // documentCount stays as-is (updated by chunk.embedded events or manual refresh)
            gapScore.setGapScore((double) incidentCount / (gapScore.getDocumentCount() + 1));
            gapScore.setLastCalculatedAt(Instant.now());
            gapRepository.save(gapScore);

            gaps.add(Map.of(
                    "serviceTag", serviceTag,
                    "incidentCount", gapScore.getIncidentCount(),
                    "documentCount", gapScore.getDocumentCount(),
                    "gapScore", gapScore.getGapScore()
            ));
        }

        gaps.sort((a, b) -> Double.compare((Double) b.get("gapScore"), (Double) a.get("gapScore")));

        return Map.of("teamId", teamId, "gaps", gaps);
    }

    public Map<String, Object> getGaps(UUID teamId) {
        List<KnowledgeGapScore> scores = gapRepository.findByTeamIdOrderByGapScoreDesc(teamId);
        List<Map<String, Object>> gaps = scores.stream()
                .map(s -> Map.<String, Object>of(
                        "serviceTag", s.getServiceTag(),
                        "incidentCount", s.getIncidentCount(),
                        "documentCount", s.getDocumentCount(),
                        "gapScore", s.getGapScore()
                )).toList();
        return Map.of("teamId", teamId, "gaps", gaps);
    }
}
