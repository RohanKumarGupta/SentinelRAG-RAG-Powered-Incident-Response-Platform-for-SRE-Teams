CREATE TABLE postmortems (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id UUID NOT NULL UNIQUE,
    team_id UUID NOT NULL,
    incident_title VARCHAR(255),
    summary TEXT,
    timeline_summary TEXT,
    root_cause TEXT,
    contributing_factors TEXT,
    action_items TEXT,
    lessons_learned TEXT,
    status VARCHAR(20) DEFAULT 'DRAFT',
    generated_by VARCHAR(20) DEFAULT 'AI',
    approved_by UUID,
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);

CREATE INDEX idx_postmortems_incident ON postmortems(incident_id);
CREATE INDEX idx_postmortems_team ON postmortems(team_id);
CREATE INDEX idx_postmortems_status ON postmortems(status);
