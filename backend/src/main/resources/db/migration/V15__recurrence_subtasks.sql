ALTER TABLE tasks ADD COLUMN parent_task_id UUID;
ALTER TABLE tasks ADD COLUMN recurrence VARCHAR(16) NOT NULL DEFAULT 'NONE';

ALTER TABLE calendar_events ADD COLUMN recurrence VARCHAR(16) NOT NULL DEFAULT 'NONE';
ALTER TABLE calendar_events ADD COLUMN series_id UUID;

CREATE INDEX idx_tasks_parent ON tasks (workspace_id, parent_task_id);
CREATE INDEX idx_cal_series ON calendar_events (workspace_id, series_id);
