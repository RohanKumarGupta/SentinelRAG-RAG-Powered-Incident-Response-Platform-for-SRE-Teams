package com.sentinelrag.analytics.service;

import com.sentinelrag.analytics.repository.IncidentMetricRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MttrService {

    private final IncidentMetricRepository metricRepository;

    public MttrService(IncidentMetricRepository metricRepository) {
        this.metricRepository = metricRepository;
    }

    public Map<String, Object> calculateMttr(UUID teamId) {
        Double overallMttr = metricRepository.findAverageTtrByTeamId(teamId);
        List<Object[]> byService = metricRepository.findAverageTtrByServiceTag(teamId);

        List<Map<String, Object>> serviceMttrs = byService.stream()
                .map(row -> Map.<String, Object>of(
                        "serviceTag", row[0] != null ? row[0] : "unknown",
                        "mttrMinutes", row[1] != null ? ((Number)row[1]).doubleValue() : 0.0,
                        "incidentCount", row[2] != null ? ((Number)row[2]).longValue() : 0L
                ))
                .toList();

        return Map.of(
                "teamId", teamId,
                "overallMttrMinutes", overallMttr != null ? overallMttr : 0.0,
                "byService", serviceMttrs
        );
    }
}
