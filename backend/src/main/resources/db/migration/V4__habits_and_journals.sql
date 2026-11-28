CREATE TABLE habits (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    title VARCHAR(200) NOT NULL,
    motivation VARCHAR(1000),
    cadence VARCHAR(32) NOT NULL,
    target_per_period INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_habits_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE
);

CREATE TABLE habit_logs (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    habit_id UUID NOT NULL,
    logged_on DATE NOT NULL,
    completed BOOLEAN NOT NULL,
    note VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_habit_logs_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_habit_logs_habit FOREIGN KEY (habit_id) REFERENCES habits (id) ON DELETE CASCADE,
    CONSTRAINT uk_habit_log_day UNIQUE (habit_id, logged_on)
);

CREATE TABLE journal_entries (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    user_id UUID NOT NULL,
    entry_type VARCHAR(32) NOT NULL,
    title VARCHAR(200),
    body VARCHAR(8000) NOT NULL,
    mood VARCHAR(32),
    exclude_from_ai BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_journal_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_journal_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_habits_workspace ON habits (workspace_id, active);
CREATE INDEX idx_habit_logs_habit_day ON habit_logs (habit_id, logged_on);
CREATE INDEX idx_journal_workspace_user ON journal_entries (workspace_id, user_id, created_at);
