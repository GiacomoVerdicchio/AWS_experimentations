# TaskFlow (AWS Experimentations)

Small Spring Boot backend for the **TaskFlow** learning project (Projects + Tasks + Dashboard), designed to be deployed on AWS (Elastic Beanstalk + RDS PostgreSQL) and run locally with Docker.

## Architecture (current)

- **Client (planned frontend / Postman / browser)** -> calls REST API.
- **Spring Boot backend (`backend/`)** -> exposes REST endpoints, business logic, JPA persistence.
- **PostgreSQL** 
  - **Local:** Docker container (`docker-compose.yml`)
  - **Cloud:** AWS RDS PostgreSQL (same schema/scripts)
- **CI/CD:** GitHub Actions (`.github/workflows/ci-cd.yml`) builds + deploys to Elastic Beanstalk.

### Main API surface
- `GET /hello` - health/smoke endpoint
- `/api/projects` - Project CRUD
- `/api/tasks` - Task CRUD + filtering (`projectId`, `status`, `priority`, `dueBefore`, `dueAfter`)
- `/api/dashboard` - aggregated counters

## Run locally (Docker + Spring Boot)

### Prerequisites
- Docker Desktop (or Docker Engine + Compose)
- JDK 21 (project uses Java 21)
- PowerShell

### 1) Configure local env file (dedicated, not committed)
Create `backend/credential.env` (this file is git-ignored):

```properties
# Spring Boot datasource
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/springboot
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=change_me

# Docker Postgres init (used on first container initialization)
POSTGRES_DB=springboot
POSTGRES_USER=postgres
POSTGRES_PASSWORD=change_me

# Optional
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
PORT=5002
```

> Spring loads this file via `spring.config.import=optional:file:./credential.env[.properties]` in `src/main/resources/application.yaml`.
> Run commands from `backend/` so the relative path resolves.

### 2) Start PostgreSQL with Docker
From `backend/`:

```powershell
docker compose --env-file credential.env up -d
docker compose --env-file credential.env ps
docker logs springboot-postgres-local
```

Connect to DB (optional):
```powershell
docker exec -it springboot-postgres-local psql -U postgres -d springboot
```

### 3) Create DB structure (schema script)
Run the SQL script against the local DB (first time / when schema changes):

```powershell
Get-Content .\db\schema.sql | docker exec -i springboot-postgres-local psql -U postgres -d springboot
```

### 4) Run backend
From `backend/`:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
.\mvnw.cmd spring-boot:run
```

Test:
```powershell
Invoke-RestMethod http://localhost:5002/hello
Invoke-RestMethod http://localhost:5002/api/projects
```

## Run on AWS (high level)
- Deploy Spring Boot app to **Elastic Beanstalk** (CI/CD already configured).
- Provision **RDS PostgreSQL**.
- Set EB environment properties (same variable names): `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `PORT` (EB expects the app on the configured port, project defaults to `5002`).
- Run `backend/db/schema.sql` against RDS (from a bastion/CloudShell/client with network access).

## DB scripts
- `backend/db/schema.sql` - creates `projects` and `tasks` tables + indexes (idempotent).
- `backend/db/seed.sql` - optional sample data.

## Notes / troubleshooting
- `docker compose down` keeps data; `docker compose down -v` deletes DB data (full reset).
- `POSTGRES_*` values are applied only on first initialization of the Postgres volume.
- If port `5432` is busy, map another host port (e.g. `"5433:5432"`) and update `SPRING_DATASOURCE_URL`.
- `credential.env` must stay out of git (contains secrets).
