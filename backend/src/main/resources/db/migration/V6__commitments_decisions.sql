CREATE TABLE stakeholders (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    role_title VARCHAR(200),
    organization VARCHAR(200),
    notes VARCHAR(2000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_stakeholders_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE
);

CREATE TABLE commitments (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    promise_text VARCHAR(2000) NOT NULL,
    stakeholder_id UUID,
    counterparty VARCHAR(200),
    promised_at DATE,
    due_at DATE,
    follow_up_at DATE,
    status VARCHAR(32) NOT NULL,
    dependencies VARCHAR(2000),
    evidence VARCHAR(4000),
    outcome VARCHAR(2000),
    linked_project_id UUID,
    linked_task_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_commitments_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_commitments_stakeholder FOREIGN KEY (stakeholder_id) REFERENCES stakeholders (id) ON DELETE SET NULL,
    CONSTRAINT fk_commitments_project FOREIGN KEY (linked_project_id) REFERENCES projects (id) ON DELETE SET NULL,
    CONSTRAINT fk_commitments_task FOREIGN KEY (linked_task_id) REFERENCES tasks (id) ON DELETE SET NULL
);

CREATE TABLE decisions (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    context_text VARCHAR(4000),
    problem VARCHAR(4000),
    objectives VARCHAR(4000),
    options_text VARCHAR(4000),
    constraints_text VARCHAR(4000),
    tradeoffs VARCHAR(4000),
    rationale VARCHAR(4000),
    consequences VARCHAR(4000),
    risks VARCHAR(4000),
    status VARCHAR(32) NOT NULL,
    decided_at DATE,
    follow_up_at DATE,
    linked_project_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_decisions_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_decisions_project FOREIGN KEY (linked_project_id) REFERENCES projects (id) ON DELETE SET NULL
);

CREATE INDEX idx_stakeholders_workspace ON stakeholders (workspace_id, name);
CREATE INDEX idx_commitments_workspace_status ON commitments (workspace_id, status, due_at);
CREATE INDEX idx_decisions_workspace_status ON decisions (workspace_id, status, decided_at);
