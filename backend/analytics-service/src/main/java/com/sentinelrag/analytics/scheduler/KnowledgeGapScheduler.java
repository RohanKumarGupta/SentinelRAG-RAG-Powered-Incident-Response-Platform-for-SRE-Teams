package com.sentinelrag.analytics.scheduler;

import com.sentinelrag.analytics.repository.IncidentMetricRepository;
import com.sentinelrag.analytics.service.KnowledgeGapService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class KnowledgeGapScheduler {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeGapScheduler.class);
    private final KnowledgeGapService knowledgeGapService;
    private final IncidentMetricRepository metricRepository;

    public KnowledgeGapScheduler(KnowledgeGapService knowledgeGapService,
                                  IncidentMetricRepository metricRepository) {
        this.knowledgeGapService = knowledgeGapService;
        this.metricRepository = metricRepository;
    }

    /** Run nightly at 2 AM to recalculate all team gap scores. */
    @Scheduled(cron = "0 0 2 * * ?")
    public void recalculateGaps() {
        log.info("Starting scheduled knowledge gap recalculation");
        for (UUID teamId : metricRepository.findDistinctTeamIds()) {
            try {
                knowledgeGapService.calculateGaps(teamId);
                log.info("Recalculated gaps for team {}", teamId);
            } catch (Exception e) {
                log.error("Failed to recalculate gaps for team {}: {}", teamId, e.getMessage());
            }
        }
        log.info("Completed scheduled knowledge gap recalculation");
    }
}
