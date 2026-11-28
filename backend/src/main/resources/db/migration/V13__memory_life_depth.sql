-- Scoped AI memory (workspace-isolated, user-controlled)
CREATE TABLE ai_memory_entries (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    kind VARCHAR(64) NOT NULL,
    content VARCHAR(4000) NOT NULL,
    sensitivity VARCHAR(32) NOT NULL DEFAULT 'PERSONAL',
    source_ref VARCHAR(300),
    exclude_from_ai BOOLEAN NOT NULL DEFAULT FALSE,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_ai_memory_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_ai_memory_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
);

CREATE INDEX idx_ai_memory_workspace_user ON ai_memory_entries (workspace_id, user_id);
CREATE INDEX idx_ai_memory_expires ON ai_memory_entries (expires_at);

-- Phase 7 life-area depth fields
ALTER TABLE life_area_items ADD COLUMN category VARCHAR(64);
ALTER TABLE life_area_items ADD COLUMN amount DECIMAL(18, 2);
ALTER TABLE life_area_items ADD COLUMN unit VARCHAR(32);
ALTER TABLE life_area_items ADD COLUMN due_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE life_area_items ADD COLUMN recorded_at TIMESTAMP WITH TIME ZONE;
