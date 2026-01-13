CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    assignee_id BIGINT,
    created_by BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'TODO',
    priority VARCHAR(50) NOT NULL DEFAULT 'MEDIUM',
    due_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE tasks
ADD CONSTRAINT check_task_status
CHECK (status IN ('TODO', 'IN_PROGRESS', 'REVIEW', 'DONE'));

ALTER TABLE tasks
ADD CONSTRAINT check_task_priority
CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT'));

CREATE INDEX idx_tasks_project_id ON tasks(project_id);
CREATE INDEX idx_tasks_assignee_id ON tasks(assignee_id);
CREATE INDEX idx_tasks_created_by ON tasks(created_by);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);

CREATE INDEX idx_tasks_project_status ON tasks(project_id, status);
CREATE INDEX idx_tasks_assignee_status ON tasks(assignee_id, status);

COMMENT ON TABLE tasks IS 'Tasks within projects';
COMMENT ON COLUMN tasks.assignee_id IS 'User assigned to this task (from User Service)';
COMMENT ON COLUMN tasks.created_by IS 'User who created this task (from User Service)';
COMMENT ON COLUMN tasks.status IS 'Current status: TODO, IN_PROGRESS, REVIEW, DONE';
COMMENT ON COLUMN tasks.priority IS 'Task priority: LOW, MEDIUM, HIGH, URGENT';