package com.sentinelrag.incident.controller;

import com.sentinelrag.incident.dto.CreateIncidentRequest;
import com.sentinelrag.incident.dto.IncidentResponse;
import com.sentinelrag.incident.dto.PostTimelineEventRequest;
import com.sentinelrag.incident.dto.TimelineEventDto;
import com.sentinelrag.incident.dto.UpdateStatusRequest;
import com.sentinelrag.incident.service.IncidentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST API for incident management.
 *
 * <p>User identity is extracted from gateway-injected headers
 * ({@code X-User-Id}, {@code X-Team-Id}, {@code X-User-Name})
 * which are set by the API gateway after JWT validation.</p>
 */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private static final Logger log = LoggerFactory.getLogger(IncidentController.class);

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    /**
     * Declares a new incident.
     *
     * @param request  creation payload
     * @param userId   injected by gateway
     * @param teamId   injected by gateway
     * @return 201 Created with the incident response
     */
    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody CreateIncidentRequest request,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-Team-Id") String teamId) {

        log.info("POST /api/incidents — user={}, team={}", userId, teamId);

        IncidentResponse response = incidentService.createIncident(
                request,
                UUID.fromString(teamId),
                UUID.fromString(userId)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves a single incident with its full timeline.
     *
     * @param id incident UUID
     * @return incident response
     */
    @GetMapping("/{id}")
    public ResponseEntity<IncidentResponse> getIncident(@PathVariable UUID id) {
        log.debug("GET /api/incidents/{}", id);
        return ResponseEntity.ok(incidentService.getIncident(id));
    }

    /**
     * Lists incidents, optionally filtered by team and/or status.
     *
     * @param teamId optional team UUID
     * @param status optional status filter (DECLARED, INVESTIGATING, etc.)
     * @return list of incidents
     */
    @GetMapping
    public ResponseEntity<List<IncidentResponse>> listIncidents(
            @RequestParam(required = false) UUID teamId,
            @RequestParam(required = false) String status) {

        log.debug("GET /api/incidents — teamId={}, status={}", teamId, status);
        return ResponseEntity.ok(incidentService.listIncidents(teamId, status));
    }

    /**
     * Transitions an incident's status.
     *
     * @param id       incident UUID
     * @param request  target status
     * @param userId   injected by gateway
     * @param userName injected by gateway
     * @return updated incident response
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<IncidentResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", defaultValue = "Unknown") String userName) {

        log.info("PATCH /api/incidents/{}/status — target={}, user={}", id, request.status(), userId);

        IncidentResponse response = incidentService.updateStatus(
                id, request, UUID.fromString(userId), userName);

        return ResponseEntity.ok(response);
    }

    /**
     * Adds a new entry to an incident's timeline.
     *
     * @param id       incident UUID
     * @param request  timeline event payload
     * @param userId   injected by gateway
     * @param userName injected by gateway
     * @return 201 Created with the timeline event DTO
     */
    @PostMapping("/{id}/timeline")
    public ResponseEntity<TimelineEventDto> addTimelineEvent(
            @PathVariable UUID id,
            @Valid @RequestBody PostTimelineEventRequest request,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Name", defaultValue = "Unknown") String userName) {

        log.info("POST /api/incidents/{}/timeline — user={}", id, userId);

        TimelineEventDto dto = incidentService.addTimelineEvent(
                id, request, UUID.fromString(userId), userName);

        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
}
