CREATE TABLE source_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    team_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    source_type VARCHAR(30) NOT NULL,
    original_filename VARCHAR(255),
    content_hash VARCHAR(64),
    status VARCHAR(20) DEFAULT 'UPLOADED',
    chunk_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE document_chunks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID REFERENCES source_documents(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    chunk_index INT NOT NULL,
    token_count INT,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT now()
);

CREATE INDEX idx_docs_team ON source_documents(team_id);
CREATE INDEX idx_chunks_doc ON document_chunks(document_id);
CREATE INDEX idx_chunks_status ON document_chunks(status);
