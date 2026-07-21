package com.sentinelrag.incident.service;

import com.sentinelrag.incident.dto.CreateIncidentRequest;
import com.sentinelrag.incident.dto.IncidentResponse;
import com.sentinelrag.incident.dto.PostTimelineEventRequest;
import com.sentinelrag.incident.dto.TimelineEventDto;
import com.sentinelrag.incident.dto.UpdateStatusRequest;
import com.sentinelrag.incident.entity.EventType;
import com.sentinelrag.incident.entity.Incident;
import com.sentinelrag.incident.entity.IncidentSeverity;
import com.sentinelrag.incident.entity.IncidentStatus;
import com.sentinelrag.incident.entity.TimelineEvent;
import com.sentinelrag.incident.exception.InvalidTransitionException;
import com.sentinelrag.incident.exception.ResourceNotFoundException;
import com.sentinelrag.incident.kafka.IncidentEventProducer;
import com.sentinelrag.incident.repository.IncidentRepository;
import com.sentinelrag.incident.repository.TimelineEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Core business logic for the incident lifecycle.
 *
 * <p>All public mutating methods are transactional. Kafka events are
 * published <em>after</em> the entity is persisted so that consumers
 * always see a consistent state in the database.</p>
 */
@Service
@Transactional
public class IncidentService {

    private static final Logger log = LoggerFactory.getLogger(IncidentService.class);

    /**
     * Allowed forward-only status transitions.
     * Key = current status, Value = set of valid target statuses.
     */
    private static final Map<IncidentStatus, Set<IncidentStatus>> VALID_TRANSITIONS = Map.of(
            IncidentStatus.DECLARED,      EnumSet.of(IncidentStatus.INVESTIGATING, IncidentStatus.MITIGATED, IncidentStatus.RESOLVED),
            IncidentStatus.INVESTIGATING, EnumSet.of(IncidentStatus.MITIGATED, IncidentStatus.RESOLVED),
            IncidentStatus.MITIGATED,     EnumSet.of(IncidentStatus.RESOLVED),
            IncidentStatus.RESOLVED,      EnumSet.noneOf(IncidentStatus.class)
    );

    private final IncidentRepository incidentRepository;
    private final TimelineEventRepository timelineEventRepository;
    private final IncidentEventProducer eventProducer;

    public IncidentService(IncidentRepository incidentRepository,
                           TimelineEventRepository timelineEventRepository,
                           IncidentEventProducer eventProducer) {
        this.incidentRepository = incidentRepository;
        this.timelineEventRepository = timelineEventRepository;
        this.eventProducer = eventProducer;
    }

    // ── Commands ──────────────────────────────────────────────────────

    /**
     * Declares a new incident, creates the initial timeline entry,
     * and publishes {@code incident.declared} to Kafka.
     *
     * @param request validated creation payload
     * @param teamId  team that owns this incident
     * @param userId  user declaring the incident
     * @return full incident response
     */
    public IncidentResponse createIncident(CreateIncidentRequest request,
                                           UUID teamId,
                                           UUID userId) {
        IncidentSeverity severity = parseSeverity(request.severity());

        Incident incident = new Incident(
                teamId,
                request.title(),
                request.description(),
                severity,
                request.serviceTag(),
                userId
        );
        incident = incidentRepository.save(incident);
        log.info("Incident declared: id={}, severity={}, team={}", incident.getId(), severity, teamId);

        // Initial timeline event
        TimelineEvent initialEvent = new TimelineEvent(
                incident.getId(),
                userId,
                "System",
                "Incident declared: " + request.title(),
                EventType.UPDATE
        );
        timelineEventRepository.save(initialEvent);

        // Publish to Kafka
        eventProducer.publishIncidentDeclared(incident);

        return toResponse(incident, List.of(initialEvent));
    }

    /**
     * Transitions an incident's status, validates the transition,
     * records a timeline event, and publishes the appropriate Kafka event.
     *
     * @param incidentId incident to update
     * @param request    target status
     * @param userId     user performing the update
     * @param userName   display name of the user
     * @return updated incident response
     * @throws ResourceNotFoundException  if the incident does not exist
     * @throws InvalidTransitionException if the transition is not allowed
     */
    public IncidentResponse updateStatus(UUID incidentId,
                                         UpdateStatusRequest request,
                                         UUID userId,
                                         String userName) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + incidentId));

        IncidentStatus targetStatus = parseStatus(request.status());
        validateTransition(incident.getStatus(), targetStatus);

        IncidentStatus previousStatus = incident.getStatus();
        incident.setStatus(targetStatus);

        if (targetStatus == IncidentStatus.RESOLVED) {
            incident.setResolvedAt(Instant.now());
        }

        incident = incidentRepository.save(incident);
        log.info("Incident {} transitioned {} -> {}", incidentId, previousStatus, targetStatus);

        // Timeline entry for the status change
        TimelineEvent statusEvent = new TimelineEvent(
                incidentId,
                userId,
                userName != null ? userName : "Unknown",
                String.format("Status changed from %s to %s", previousStatus, targetStatus),
                EventType.STATUS_CHANGE
        );
        timelineEventRepository.save(statusEvent);

        // Publish appropriate Kafka event
        if (targetStatus == IncidentStatus.RESOLVED) {
            eventProducer.publishIncidentResolved(incident);
        } else {
            eventProducer.publishIncidentUpdated(incident);
        }

        List<TimelineEvent> timeline = timelineEventRepository
                .findByIncidentIdOrderByCreatedAtAsc(incidentId);
        return toResponse(incident, timeline);
    }

    /**
     * Appends a new event to an incident's timeline.
     *
     * @param incidentId incident to annotate
     * @param request    timeline event content
     * @param userId     author user id
     * @param userName   author display name
     * @return the newly created timeline event DTO
     */
    public TimelineEventDto addTimelineEvent(UUID incidentId,
                                             PostTimelineEventRequest request,
                                             UUID userId,
                                             String userName) {
        if (!incidentRepository.existsById(incidentId)) {
            throw new ResourceNotFoundException("Incident not found: " + incidentId);
        }

        EventType eventType = parseEventType(request.effectiveEventType());

        TimelineEvent event = new TimelineEvent(
                incidentId,
                userId,
                userName != null ? userName : "Unknown",
                request.content(),
                eventType
        );
        event = timelineEventRepository.save(event);
        log.debug("Timeline event added to incident {}: type={}", incidentId, eventType);

        return toTimelineDto(event);
    }

    // ── Queries ───────────────────────────────────────────────────────

    /**
     * Retrieves a single incident with its full timeline.
     *
     * @param id incident UUID
     * @return incident response with timeline events
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public IncidentResponse getIncident(UUID id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + id));

        List<TimelineEvent> timeline = timelineEventRepository
                .findByIncidentIdOrderByCreatedAtAsc(id);

        return toResponse(incident, timeline);
    }

    /**
     * Lists incidents, optionally filtered by team and/or status.
     *
     * @param teamId optional team filter
     * @param status optional status filter
     * @return list of incident responses (without timeline events for performance)
     */
    @Transactional(readOnly = true)
    public List<IncidentResponse> listIncidents(UUID teamId, String status) {
        List<Incident> incidents;

        if (teamId != null && status != null && !status.isBlank()) {
            IncidentStatus parsedStatus = parseStatus(status);
            incidents = incidentRepository.findByTeamIdAndStatusOrderByDeclaredAtDesc(teamId, parsedStatus);
        } else if (teamId != null) {
            incidents = incidentRepository.findByTeamIdOrderByDeclaredAtDesc(teamId);
        } else if (status != null && !status.isBlank()) {
            IncidentStatus parsedStatus = parseStatus(status);
            incidents = incidentRepository.findByStatusOrderByDeclaredAtDesc(parsedStatus);
        } else {
            incidents = incidentRepository.findAll();
        }

        return incidents.stream()
                .map(i -> toResponse(i, List.of()))
                .toList();
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private void validateTransition(IncidentStatus current, IncidentStatus target) {
        Set<IncidentStatus> allowed = VALID_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(target)) {
            throw new InvalidTransitionException(
                    String.format("Cannot transition from %s to %s. Allowed: %s", current, target, allowed));
        }
    }

    private IncidentSeverity parseSeverity(String value) {
        try {
            return IncidentSeverity.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid severity: " + value +
                    ". Allowed: SEV1, SEV2, SEV3, SEV4");
        }
    }

    private IncidentStatus parseStatus(String value) {
        try {
            return IncidentStatus.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + value +
                    ". Allowed: DECLARED, INVESTIGATING, MITIGATED, RESOLVED");
        }
    }

    private EventType parseEventType(String value) {
        try {
            return EventType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid event type: " + value +
                    ". Allowed: UPDATE, STATUS_CHANGE, MITIGATION, ROOT_CAUSE, ACTION_ITEM");
        }
    }

    private IncidentResponse toResponse(Incident incident, List<TimelineEvent> timeline) {
        List<TimelineEventDto> eventDtos = timeline.stream()
                .map(this::toTimelineDto)
                .toList();

        return new IncidentResponse(
                incident.getId(),
                incident.getTeamId(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity().name(),
                incident.getStatus().name(),
                incident.getServiceTag(),
                incident.getDeclaredBy(),
                incident.getDeclaredAt(),
                incident.getResolvedAt(),
                eventDtos
        );
    }

    private TimelineEventDto toTimelineDto(TimelineEvent event) {
        return new TimelineEventDto(
                event.getId(),
                event.getIncidentId(),
                event.getAuthorId(),
                event.getAuthorName(),
                event.getContent(),
                event.getEventType().name(),
                event.getCreatedAt()
        );
    }
}
