package com.sentinelrag.postmortem.controller;

import com.sentinelrag.postmortem.dto.PostmortemResponse;
import com.sentinelrag.postmortem.dto.UpdatePostmortemRequest;
import com.sentinelrag.postmortem.service.PostmortemDraftService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/postmortems")
public class PostmortemController {

    private final PostmortemDraftService postmortemDraftService;

    public PostmortemController(PostmortemDraftService postmortemDraftService) {
        this.postmortemDraftService = postmortemDraftService;
    }

    @GetMapping("/incident/{incidentId}")
    public ResponseEntity<PostmortemResponse> getByIncident(@PathVariable UUID incidentId) {
        PostmortemResponse response = postmortemDraftService.getByIncidentId(incidentId);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostmortemResponse> getById(@PathVariable UUID id) {
        PostmortemResponse response = postmortemDraftService.getById(id);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<PostmortemResponse>> listByTeam(@RequestParam UUID teamId) {
        return ResponseEntity.ok(postmortemDraftService.listByTeam(teamId));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PostmortemResponse> update(
            @PathVariable UUID id, @RequestBody UpdatePostmortemRequest request) {
        return ResponseEntity.ok(postmortemDraftService.update(id, request));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<PostmortemResponse> approve(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID approverId = userId != null ? UUID.fromString(userId) : null;
        return ResponseEntity.ok(postmortemDraftService.approve(id, approverId));
    }
}
