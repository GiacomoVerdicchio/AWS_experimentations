-- TaskFlow local/cloud PostgreSQL schema
-- Run this against the target database (local Docker DB or AWS RDS PostgreSQL).

CREATE SCHEMA IF NOT EXISTS springboot;

CREATE TABLE IF NOT EXISTS springboot.projects (
    id          BIGSERIAL     PRIMARY KEY,
    name        VARCHAR(120)  NOT NULL,
    description VARCHAR(1000),
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS springboot.tasks (
    id          BIGSERIAL     PRIMARY KEY,
    project_id  BIGINT        NOT NULL REFERENCES springboot.projects (id) ON DELETE CASCADE,
    title       VARCHAR(160)  NOT NULL,
    description VARCHAR(2000),
    status      VARCHAR(20)   NOT NULL DEFAULT 'TODO',
    priority    VARCHAR(20)   NOT NULL DEFAULT 'MEDIUM',
    due_date    DATE,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_tasks_status   CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE')),
    CONSTRAINT chk_tasks_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH'))
);

CREATE INDEX IF NOT EXISTS idx_tasks_project_id ON springboot.tasks (project_id);
CREATE INDEX IF NOT EXISTS idx_tasks_status     ON springboot.tasks (status);
CREATE INDEX IF NOT EXISTS idx_tasks_priority   ON springboot.tasks (priority);
CREATE INDEX IF NOT EXISTS idx_tasks_due_date    ON springboot.tasks (due_date);
