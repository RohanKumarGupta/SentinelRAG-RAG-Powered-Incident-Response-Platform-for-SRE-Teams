package com.sentinelrag.incident.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Root aggregate for an incident. Maps to the {@code incidents} table.
 */
@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "team_id", nullable = false)
    private UUID teamId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IncidentStatus status = IncidentStatus.DECLARED;

    @Column(name = "service_tag", length = 100)
    private String serviceTag;

    @Column(name = "declared_by")
    private UUID declaredBy;

    @Column(name = "declared_at")
    private Instant declaredAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // ── lifecycle callbacks ──────────────────────────────────────────

    /**
     * Automatically refreshes {@code updatedAt} before every update flush.
     */
    @PreUpdate
    public void onPreUpdate() {
        this.updatedAt = Instant.now();
    }

    // ── constructors ─────────────────────────────────────────────────

    protected Incident() {
        // JPA
    }

    /**
     * Convenience constructor for programmatic creation.
     */
    public Incident(UUID teamId, String title, String description,
                    IncidentSeverity severity, String serviceTag, UUID declaredBy) {
        this.teamId = teamId;
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.status = IncidentStatus.DECLARED;
        this.serviceTag = serviceTag;
        this.declaredBy = declaredBy;
        this.declaredAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    // ── getters & setters ────────────────────────────────────────────

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public IncidentSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(IncidentSeverity severity) {
        this.severity = severity;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public String getServiceTag() {
        return serviceTag;
    }

    public void setServiceTag(String serviceTag) {
        this.serviceTag = serviceTag;
    }

    public UUID getDeclaredBy() {
        return declaredBy;
    }

    public void setDeclaredBy(UUID declaredBy) {
        this.declaredBy = declaredBy;
    }

    public Instant getDeclaredAt() {
        return declaredAt;
    }

    public void setDeclaredAt(Instant declaredAt) {
        this.declaredAt = declaredAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
