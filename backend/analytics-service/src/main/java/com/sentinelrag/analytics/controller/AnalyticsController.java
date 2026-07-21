package com.sentinelrag.analytics.controller;

import com.sentinelrag.analytics.service.KnowledgeGapService;
import com.sentinelrag.analytics.service.MttrService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final MttrService mttrService;
    private final KnowledgeGapService knowledgeGapService;

    public AnalyticsController(MttrService mttrService, KnowledgeGapService knowledgeGapService) {
        this.mttrService = mttrService;
        this.knowledgeGapService = knowledgeGapService;
    }

    @GetMapping("/mttr")
    public ResponseEntity<Map<String, Object>> getMttr(@RequestParam UUID teamId) {
        return ResponseEntity.ok(mttrService.calculateMttr(teamId));
    }

    @GetMapping("/knowledge-gaps")
    public ResponseEntity<Map<String, Object>> getKnowledgeGaps(@RequestParam UUID teamId) {
        return ResponseEntity.ok(knowledgeGapService.getGaps(teamId));
    }

    @PostMapping("/knowledge-gaps/recalculate")
    public ResponseEntity<Map<String, Object>> recalculateGaps(@RequestParam UUID teamId) {
        return ResponseEntity.ok(knowledgeGapService.calculateGaps(teamId));
    }
}
