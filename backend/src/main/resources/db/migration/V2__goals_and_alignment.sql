CREATE TABLE life_domains (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(1000),
    importance_weight INT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_life_domains_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT ck_life_domains_weight CHECK (importance_weight >= 1 AND importance_weight <= 10)
);

CREATE TABLE goals (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    life_domain_id UUID,
    title VARCHAR(300) NOT NULL,
    statement VARCHAR(2000),
    motivation VARCHAR(2000),
    category VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    measurement_type VARCHAR(32) NOT NULL,
    baseline_value DOUBLE PRECISION,
    target_value DOUBLE PRECISION,
    current_value DOUBLE PRECISION,
    unit VARCHAR(64),
    start_at TIMESTAMP WITH TIME ZONE,
    target_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_goals_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_goals_life_domain FOREIGN KEY (life_domain_id) REFERENCES life_domains (id) ON DELETE SET NULL
);

CREATE TABLE key_results (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    goal_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    target_value DOUBLE PRECISION,
    current_value DOUBLE PRECISION,
    unit VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_kr_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_kr_goal FOREIGN KEY (goal_id) REFERENCES goals (id) ON DELETE CASCADE
);

CREATE TABLE milestones (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    goal_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    due_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_ms_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_ms_goal FOREIGN KEY (goal_id) REFERENCES goals (id) ON DELETE CASCADE
);

CREATE TABLE goal_task_links (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    goal_id UUID NOT NULL,
    task_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_gtl_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_gtl_goal FOREIGN KEY (goal_id) REFERENCES goals (id) ON DELETE CASCADE,
    CONSTRAINT fk_gtl_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT uk_gtl_goal_task UNIQUE (goal_id, task_id)
);

CREATE INDEX idx_life_domains_workspace ON life_domains (workspace_id);
CREATE INDEX idx_goals_workspace_status ON goals (workspace_id, status);
CREATE INDEX idx_kr_goal ON key_results (goal_id);
CREATE INDEX idx_milestones_goal ON milestones (goal_id);
CREATE INDEX idx_gtl_task ON goal_task_links (task_id);
CREATE INDEX idx_gtl_goal ON goal_task_links (goal_id);
