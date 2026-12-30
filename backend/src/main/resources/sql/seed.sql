-- Optional local seed data for TaskFlow
-- Safe to run manually after schema.sql (not idempotent by unique key).

INSERT INTO projects (name, description)
SELECT 'TaskFlow MVP', 'Initial AWS learning project'
WHERE NOT EXISTS (SELECT 1 FROM projects WHERE name = 'TaskFlow MVP');

INSERT INTO tasks (project_id, title, description, status, priority, due_date)
SELECT p.id, 'Set up backend', 'Create Spring Boot APIs', 'DONE', 'HIGH', CURRENT_DATE
FROM projects p
WHERE p.name = 'TaskFlow MVP'
  AND NOT EXISTS (SELECT 1 FROM tasks t WHERE t.project_id = p.id AND t.title = 'Set up backend');
