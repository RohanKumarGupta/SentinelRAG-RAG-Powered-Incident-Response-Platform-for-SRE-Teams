package com.sentinelrag.analytics.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "knowledge_gap_scores")
public class KnowledgeGapScore {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "team_id") private UUID teamId;
    @Column(name = "service_tag") private String serviceTag;
    @Column(name = "incident_count") private int incidentCount;
    @Column(name = "document_count") private int documentCount;
    @Column(name = "gap_score") private double gapScore;
    @Column(name = "last_calculated_at") private Instant lastCalculatedAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTeamId() { return teamId; }
    public void setTeamId(UUID teamId) { this.teamId = teamId; }
    public String getServiceTag() { return serviceTag; }
    public void setServiceTag(String serviceTag) { this.serviceTag = serviceTag; }
    public int getIncidentCount() { return incidentCount; }
    public void setIncidentCount(int incidentCount) { this.incidentCount = incidentCount; }
    public int getDocumentCount() { return documentCount; }
    public void setDocumentCount(int documentCount) { this.documentCount = documentCount; }
    public double getGapScore() { return gapScore; }
    public void setGapScore(double gapScore) { this.gapScore = gapScore; }
    public Instant getLastCalculatedAt() { return lastCalculatedAt; }
    public void setLastCalculatedAt(Instant lastCalculatedAt) { this.lastCalculatedAt = lastCalculatedAt; }
}
