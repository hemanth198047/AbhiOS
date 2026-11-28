CREATE TABLE user_ai_settings (
    user_id UUID PRIMARY KEY,
    profile VARCHAR(32) NOT NULL DEFAULT 'ZERO_COST',
    auto_select BOOLEAN NOT NULL DEFAULT TRUE,
    preferred_provider VARCHAR(64),
    preferred_model VARCHAR(128),
    ollama_base_url VARCHAR(512) NOT NULL DEFAULT 'http://127.0.0.1:11434',
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_user_ai_settings_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE life_area_items (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    area VARCHAR(32) NOT NULL,
    title VARCHAR(300) NOT NULL,
    notes TEXT,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    exclude_from_ai BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_life_area_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
);

CREATE INDEX idx_life_area_workspace_area ON life_area_items (workspace_id, area);
