CREATE TABLE notes (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    user_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    body VARCHAR(20000) NOT NULL,
    note_type VARCHAR(32) NOT NULL,
    tags VARCHAR(1000),
    pinned BOOLEAN NOT NULL DEFAULT FALSE,
    exclude_from_ai BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_notes_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_notes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE note_links (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    source_note_id UUID NOT NULL,
    target_note_id UUID NOT NULL,
    link_label VARCHAR(120),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_note_links_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_note_links_source FOREIGN KEY (source_note_id) REFERENCES notes (id) ON DELETE CASCADE,
    CONSTRAINT fk_note_links_target FOREIGN KEY (target_note_id) REFERENCES notes (id) ON DELETE CASCADE,
    CONSTRAINT uk_note_link UNIQUE (workspace_id, source_note_id, target_note_id)
);

CREATE INDEX idx_notes_workspace_updated ON notes (workspace_id, updated_at);
CREATE INDEX idx_notes_workspace_title ON notes (workspace_id, title);
CREATE INDEX idx_note_links_source ON note_links (workspace_id, source_note_id);
