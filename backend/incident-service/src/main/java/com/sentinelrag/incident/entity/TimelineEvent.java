package com.sentinelrag.incident.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * An append-only entry on an incident's timeline.
 * Maps to the {@code timeline_events} table.
 */
@Entity
@Table(name = "timeline_events")
public class TimelineEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "author_id")
    private UUID authorId;

    @Column(name = "author_name", length = 150)
    private String authorName;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private EventType eventType = EventType.UPDATE;

    @Column(name = "created_at")
    private Instant createdAt;

    // ── constructors ─────────────────────────────────────────────────

    protected TimelineEvent() {
        // JPA
    }

    /**
     * Creates a new timeline event.
     *
     * @param incidentId the parent incident
     * @param authorId   the user who created this event
     * @param authorName display name of the author
     * @param content    free-text content
     * @param eventType  discriminator for the kind of event
     */
    public TimelineEvent(UUID incidentId, UUID authorId, String authorName,
                         String content, EventType eventType) {
        this.incidentId = incidentId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.content = content;
        this.eventType = eventType;
        this.createdAt = Instant.now();
    }

    // ── getters & setters ────────────────────────────────────────────

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(UUID incidentId) {
        this.incidentId = incidentId;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public void setAuthorId(UUID authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
