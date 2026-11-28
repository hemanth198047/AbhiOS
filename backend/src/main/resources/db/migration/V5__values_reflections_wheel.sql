CREATE TABLE personal_values (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(2000),
    rank_order INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_values_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE
);

CREATE TABLE behavioral_reflections (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    user_id UUID NOT NULL,
    situation VARCHAR(2000) NOT NULL,
    trigger_text VARCHAR(1000),
    emotion VARCHAR(200),
    behavior VARCHAR(2000),
    consequence VARCHAR(2000),
    alternative_response VARCHAR(2000),
    lesson VARCHAR(2000),
    future_intention VARCHAR(2000),
    exclude_from_ai BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_bref_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_bref_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE wheel_assessments (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    user_id UUID NOT NULL,
    assessed_on DATE NOT NULL,
    notes VARCHAR(2000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_wheel_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT fk_wheel_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE wheel_scores (
    id UUID PRIMARY KEY,
    assessment_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    domain_name VARCHAR(120) NOT NULL,
    score INT NOT NULL,
    CONSTRAINT fk_wheel_scores_assessment FOREIGN KEY (assessment_id) REFERENCES wheel_assessments (id) ON DELETE CASCADE,
    CONSTRAINT fk_wheel_scores_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id) ON DELETE CASCADE,
    CONSTRAINT ck_wheel_score CHECK (score >= 1 AND score <= 10)
);

CREATE INDEX idx_values_workspace ON personal_values (workspace_id, rank_order);
CREATE INDEX idx_bref_workspace_user ON behavioral_reflections (workspace_id, user_id, created_at);
CREATE INDEX idx_wheel_workspace_user ON wheel_assessments (workspace_id, user_id, assessed_on);
