CREATE TABLE calendar_events (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    notes VARCHAR(2000),
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
    all_day BOOLEAN NOT NULL DEFAULT FALSE,
    event_type VARCHAR(32) NOT NULL,
    linked_task_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_cal_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_cal_task FOREIGN KEY (linked_task_id) REFERENCES tasks (id) ON DELETE SET NULL,
    CONSTRAINT ck_cal_range CHECK (ends_at > starts_at)
);

CREATE INDEX idx_cal_workspace_range ON calendar_events (workspace_id, starts_at, ends_at);
