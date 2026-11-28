CREATE TABLE skills (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(120),
    description VARCHAR(2000),
    current_level INT NOT NULL,
    target_level INT NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_skills_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT ck_skill_levels CHECK (current_level >= 0 AND current_level <= 10 AND target_level >= 0 AND target_level <= 10)
);

CREATE TABLE learning_roadmaps (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    skill_id UUID,
    title VARCHAR(300) NOT NULL,
    objective VARCHAR(4000),
    status VARCHAR(32) NOT NULL,
    target_at DATE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_roadmaps_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_roadmaps_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE SET NULL
);

CREATE TABLE learning_milestones (
    id UUID PRIMARY KEY,
    roadmap_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    title VARCHAR(300) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(32) NOT NULL,
    due_at DATE,
    completed_at TIMESTAMP WITH TIME ZONE,
    sort_order INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_lm_roadmap FOREIGN KEY (roadmap_id) REFERENCES learning_roadmaps (id) ON DELETE CASCADE,
    CONSTRAINT fk_lm_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE
);

CREATE TABLE flashcards (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    skill_id UUID,
    front_text VARCHAR(2000) NOT NULL,
    back_text VARCHAR(4000) NOT NULL,
    ease_factor DOUBLE PRECISION NOT NULL,
    interval_days INT NOT NULL,
    repetitions INT NOT NULL,
    due_on DATE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_flashcards_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_flashcards_skill FOREIGN KEY (skill_id) REFERENCES skills (id) ON DELETE SET NULL
);

CREATE INDEX idx_skills_workspace ON skills (workspace_id, name);
CREATE INDEX idx_roadmaps_workspace ON learning_roadmaps (workspace_id, status);
CREATE INDEX idx_flashcards_due ON flashcards (workspace_id, due_on);
