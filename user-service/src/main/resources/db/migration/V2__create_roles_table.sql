CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255)
);

-- Insert default roles
INSERT INTO roles (name, description) VALUES
('ROLE_ADMIN', 'System administrator with full access'),
('ROLE_TEAM_LEADER', 'Can create projects and assign tasks'),
('ROLE_MEMBER', 'Regular team member');