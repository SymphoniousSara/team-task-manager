CREATE TABLE projects (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    team_id BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE projects
ADD CONSTRAINT check_project_status
CHECK (status IN ('ACTIVE', 'ARCHIVED', 'COMPLETED'));

CREATE INDEX idx_projects_team_id ON projects(team_id);
CREATE INDEX idx_projects_created_by ON projects(created_by);
CREATE INDEX idx_projects_status ON projects(status);

COMMENT ON TABLE projects IS 'Projects belonging to teams';
COMMENT ON COLUMN projects.team_id IS 'Reference to team in User Service';
COMMENT ON COLUMN projects.created_by IS 'Reference to user in User Service';