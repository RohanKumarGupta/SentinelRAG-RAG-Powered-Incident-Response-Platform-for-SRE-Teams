package com.sentinelrag.analytics.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incident_metrics")
public class IncidentMetric {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "incident_id", unique = true) private UUID incidentId;
    @Column(name = "team_id") private UUID teamId;
    @Column(name = "service_tag") private String serviceTag;
    private String severity;
    @Column(name = "declared_at") private Instant declaredAt;
    @Column(name = "resolved_at") private Instant resolvedAt;
    @Column(name = "time_to_resolve_minutes") private Long timeToResolveMinutes;
    @Column(name = "created_at") private Instant createdAt = Instant.now();

    // Getters and setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }
    public UUID getTeamId() { return teamId; }
    public void setTeamId(UUID teamId) { this.teamId = teamId; }
    public String getServiceTag() { return serviceTag; }
    public void setServiceTag(String serviceTag) { this.serviceTag = serviceTag; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public Instant getDeclaredAt() { return declaredAt; }
    public void setDeclaredAt(Instant declaredAt) { this.declaredAt = declaredAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
    public Long getTimeToResolveMinutes() { return timeToResolveMinutes; }
    public void setTimeToResolveMinutes(Long timeToResolveMinutes) { this.timeToResolveMinutes = timeToResolveMinutes; }
    public Instant getCreatedAt() { return createdAt; }
}
