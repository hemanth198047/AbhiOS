CREATE TABLE meetings (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    objectives VARCHAR(4000),
    agenda VARCHAR(8000),
    notes VARCHAR(8000),
    location_or_link VARCHAR(500),
    starts_at TIMESTAMP WITH TIME ZONE,
    ends_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(32) NOT NULL,
    linked_calendar_event_id UUID,
    linked_project_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_meetings_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_meetings_calendar FOREIGN KEY (linked_calendar_event_id) REFERENCES calendar_events (id) ON DELETE SET NULL,
    CONSTRAINT fk_meetings_project FOREIGN KEY (linked_project_id) REFERENCES projects (id) ON DELETE SET NULL
);

CREATE TABLE meeting_participants (
    id UUID PRIMARY KEY,
    meeting_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    stakeholder_id UUID,
    display_name VARCHAR(200) NOT NULL,
    role_in_meeting VARCHAR(120),
    CONSTRAINT fk_mp_meeting FOREIGN KEY (meeting_id) REFERENCES meetings (id) ON DELETE CASCADE,
    CONSTRAINT fk_mp_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_mp_stakeholder FOREIGN KEY (stakeholder_id) REFERENCES stakeholders (id) ON DELETE SET NULL
);

CREATE TABLE meeting_actions (
    id UUID PRIMARY KEY,
    meeting_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    description VARCHAR(2000) NOT NULL,
    owner_name VARCHAR(200),
    due_at DATE,
    status VARCHAR(32) NOT NULL,
    linked_commitment_id UUID,
    linked_task_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_ma_meeting FOREIGN KEY (meeting_id) REFERENCES meetings (id) ON DELETE CASCADE,
    CONSTRAINT fk_ma_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_ma_commitment FOREIGN KEY (linked_commitment_id) REFERENCES commitments (id) ON DELETE SET NULL,
    CONSTRAINT fk_ma_task FOREIGN KEY (linked_task_id) REFERENCES tasks (id) ON DELETE SET NULL
);

CREATE INDEX idx_meetings_workspace_starts ON meetings (workspace_id, starts_at);
CREATE INDEX idx_ma_meeting ON meeting_actions (meeting_id, status);
