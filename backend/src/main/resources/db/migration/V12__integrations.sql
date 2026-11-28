CREATE TABLE integration_connections (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    provider_key VARCHAR(64) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    display_name VARCHAR(120) NOT NULL,
    config_json TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_integration_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id),
    CONSTRAINT uq_integration_workspace_provider UNIQUE (workspace_id, provider_key)
);

CREATE INDEX idx_integration_workspace ON integration_connections (workspace_id);
