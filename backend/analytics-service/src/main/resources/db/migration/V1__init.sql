CREATE TABLE incident_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id UUID NOT NULL UNIQUE,
    team_id UUID NOT NULL,
    service_tag VARCHAR(100),
    severity VARCHAR(20),
    declared_at TIMESTAMP,
    resolved_at TIMESTAMP,
    time_to_resolve_minutes BIGINT,
    created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE knowledge_gap_scores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    team_id UUID NOT NULL,
    service_tag VARCHAR(100) NOT NULL,
    incident_count INT DEFAULT 0,
    document_count INT DEFAULT 0,
    gap_score DOUBLE PRECISION DEFAULT 0.0,
    last_calculated_at TIMESTAMP DEFAULT now(),
    UNIQUE(team_id, service_tag)
);

CREATE INDEX idx_metrics_team ON incident_metrics(team_id);
CREATE INDEX idx_metrics_service ON incident_metrics(service_tag);
CREATE INDEX idx_gaps_team ON knowledge_gap_scores(team_id);
