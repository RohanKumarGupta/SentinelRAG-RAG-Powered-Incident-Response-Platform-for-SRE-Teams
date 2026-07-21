CREATE TABLE incidents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    team_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'DECLARED',
    service_tag VARCHAR(100),
    declared_by UUID,
    declared_at TIMESTAMP DEFAULT now(),
    resolved_at TIMESTAMP,
    updated_at TIMESTAMP DEFAULT now()
);

CREATE TABLE timeline_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id UUID REFERENCES incidents(id) ON DELETE CASCADE,
    author_id UUID,
    author_name VARCHAR(150),
    content TEXT NOT NULL,
    event_type VARCHAR(30) NOT NULL DEFAULT 'UPDATE',
    created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE war_room_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id UUID REFERENCES incidents(id) ON DELETE CASCADE,
    sender_id UUID,
    sender_name VARCHAR(150),
    content TEXT NOT NULL,
    message_type VARCHAR(20) DEFAULT 'CHAT',
    created_at TIMESTAMP DEFAULT now()
);

CREATE INDEX idx_incidents_team ON incidents(team_id);
CREATE INDEX idx_incidents_status ON incidents(status);
CREATE INDEX idx_timeline_incident ON timeline_events(incident_id);
CREATE INDEX idx_warroom_incident ON war_room_messages(incident_id);
