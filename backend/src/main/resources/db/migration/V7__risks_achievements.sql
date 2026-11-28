CREATE TABLE risks (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    description VARCHAR(4000),
    category VARCHAR(64),
    likelihood VARCHAR(32) NOT NULL,
    impact VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    mitigation VARCHAR(4000),
    owner_name VARCHAR(200),
    review_at DATE,
    linked_project_id UUID,
    linked_decision_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_risks_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_risks_project FOREIGN KEY (linked_project_id) REFERENCES projects (id) ON DELETE SET NULL,
    CONSTRAINT fk_risks_decision FOREIGN KEY (linked_decision_id) REFERENCES decisions (id) ON DELETE SET NULL
);

CREATE TABLE achievements (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    user_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    description VARCHAR(4000),
    evidence VARCHAR(4000),
    achieved_on DATE NOT NULL,
    category VARCHAR(64),
    linked_project_id UUID,
    linked_goal_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_achievements_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_achievements_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_achievements_project FOREIGN KEY (linked_project_id) REFERENCES projects (id) ON DELETE SET NULL,
    CONSTRAINT fk_achievements_goal FOREIGN KEY (linked_goal_id) REFERENCES goals (id) ON DELETE SET NULL
);

CREATE INDEX idx_risks_workspace_status ON risks (workspace_id, status, review_at);
CREATE INDEX idx_achievements_workspace_user ON achievements (workspace_id, user_id, achieved_on);
