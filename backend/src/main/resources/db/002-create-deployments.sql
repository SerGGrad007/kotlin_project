CREATE TABLE IF NOT EXISTS deployments (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id),
    created_at TIMESTAMPTZ NOT NULL,
    file_count INTEGER NOT NULL CHECK (file_count > 0),
    total_bytes BIGINT NOT NULL CHECK (total_bytes >= 0),
    UNIQUE (project_id, id)
);

CREATE TABLE IF NOT EXISTS project_publications (
    project_id UUID PRIMARY KEY REFERENCES projects(id),
    deployment_id UUID NOT NULL,
    FOREIGN KEY (project_id, deployment_id) REFERENCES deployments(project_id, id)
);
