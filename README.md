# kotlin_project

Course project: a platform for publishing static websites.

## Current stage

The Kotlin/Ktor backend supports projects in PostgreSQL and ZIP publication of
static websites. Each successful upload becomes the active site for the project.
The API lists deployment history and can activate an earlier version without
uploading its ZIP again. Project names may repeat; UUIDs identify projects uniquely.
The Kotlin/JS web client manages projects, uploads and version activation.
Android and local AI landing-page generation are subsequent stages.

This is a local prototype without authentication. Keep the backend and database
bound to localhost until authentication and deployment configuration are added.

## Requirements

- JDK 21 (JAVA_HOME must point to its installation directory).
- Docker Desktop running with Linux containers and Docker Compose available.
- Internet access for the initial Gradle, dependencies and PostgreSQL image downloads.
- The first web build also downloads Node.js, Yarn and webpack through Gradle.

The Gradle Wrapper is included. Commands below run from the repository root.

## Start the database and backend (PowerShell)

Choose a password for the local development database and keep using the same
password in later terminal sessions. The example is for local development only.

```powershell
$env:DATABASE_PASSWORD = "local-platform-dev"
docker compose up -d --wait db
.\gradlew.bat :backend:build
.\gradlew.bat :backend:databaseTest
.\gradlew.bat :backend:run
```

Both Compose and the backend read DATABASE_PASSWORD from the same terminal.
The backend runs on the host computer, while only PostgreSQL runs in Docker.
If the database cannot be reached, application startup fails instead of silently
switching to temporary in-memory storage.

Open http://localhost:8080/health: expected response `OK`.
This endpoint checks that the server is alive; it is not a continuous database
readiness check. Open http://localhost:8080/ for the management panel.
Stop the backend with Ctrl+C. Stop the database without removing its data using:

```powershell
docker compose stop db
```

Database files live in the named volume `postgres_data`. A normal container
restart or `docker compose down` preserves the volume. Do not use `down -v`
unless you intentionally want to erase the database.

PostgreSQL uses POSTGRES_USER/POSTGRES_PASSWORD only when initializing an empty
volume. Changing the environment variable later does not change the stored password.
If authentication fails after reopening PowerShell, restore the original password.

## Try the API

Leave the backend running. Open a second PowerShell window; it does not need
database credentials to call the HTTP API.

```powershell
$baseUrl = "http://localhost:8080"
$body = @{ name = "My portfolio" } | ConvertTo-Json
$project = Invoke-RestMethod -Method Post -Uri "$baseUrl/api/projects" -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes($body))
$project
Invoke-RestMethod "$baseUrl/api/projects" | Format-Table
Invoke-RestMethod "$baseUrl/api/projects/$($project.id)"
```

Restart the backend and fetch the list again: the project must still exist.
For a stronger persistence check, stop the backend, run `docker compose restart db`,
wait for `docker compose up -d --wait db`, then start the backend and fetch the list.

| Request | Successful response |
| --- | --- |
| `GET /health` | `200`, plain text `OK` |
| `POST /api/projects` with `{"name":"My portfolio"}` | `201`, project object and Location header |
| `GET /api/projects` | `200`, array, newest first; `[]` for an empty database |
| `GET /api/projects/{id}` | `200`, project object |

Project JSON contains `id` (UUID), `name` and `createdAt` (UTC ISO timestamp).
Names are trimmed and must contain 1-80 Kotlin Char units after trimming.
The display name is not a filename or URL path. The current list is unpaginated.

| Error | Status / JSON code |
| --- | --- |
| Empty or overlong name | `400 / INVALID_NAME` |
| Malformed JSON or missing required name | `400 / INVALID_REQUEST` |
| Unsupported request content type | `415 / UNSUPPORTED_MEDIA_TYPE` |
| Malformed project UUID | `400 / INVALID_ID` |
| Unknown project UUID | `404 / PROJECT_NOT_FOUND` |
| Unexpected server/database error | `500 / INTERNAL_ERROR` |

Handled errors have the form `{"code":"...","message":"..."}`.

## Configuration

| Environment variable | Default | Purpose |
| --- | --- | --- |
| HOST | 127.0.0.1 | Backend listening interface |
| PORT | 8080 | Backend HTTP port (1-65535) |
| SITE_PORT | 8081 | Static website server port; must differ from PORT |
| SITE_BASE_URL | http://localhost:SITE_PORT | Base URL used in returned publication links |
| DATA_DIR | data | Local website storage; relative to process working directory |
| DATABASE_URL | jdbc:postgresql://localhost:5432/platform | JDBC connection URL |
| DATABASE_USER | platform | Database role |
| DATABASE_PASSWORD | required, no default | Database password |

Compose creates a database named `platform` and publishes port 5432 only on
127.0.0.1. For a different existing server, change the backend environment variables.
The backend does not automatically load `.env` files.
When launching through IntelliJ IDEA, set DATABASE_PASSWORD in the Run Configuration.

## Verification

```powershell
.\gradlew.bat :backend:test
.\gradlew.bat :backend:databaseTest
```

- `test` runs HTTP contract and input-validation tests using a test-only repository.
  It does not need Docker and is included in `build`.
- `databaseTest` uses real PostgreSQL and requires the database and credentials.
  It tests reopening the repository, exact storage of SQL-like text, and concurrent
  inserts in an isolated random schema. It removes only that schema afterwards.
  It fails if PostgreSQL is unavailable; it does not silently skip.
- `build` alone does not run `databaseTest`. Run both before committing this step.

## Code layout

- `Application.kt`: startup, JSON conversion, error handling and route registration.
- `project/Project.kt`: JSON request, response and error types.
- `project/ProjectRoutes.kt`: HTTP routes and input validation.
- `project/ProjectRepository.kt`: storage interface.
- `project/PostgresProjectRepository.kt`: SQL and JDBC implementation.
- `database/DatabaseConfig.kt`: environment-based connection settings.
- `resources/db/001-create-projects.sql`: initial projects table.
- `compose.yaml`: local PostgreSQL service and persistent volume.

SQL statements use parameters for user input. JDBC operations run on Dispatchers.IO
and close connections using `use`. For this small prototype each operation opens
its own connection; a connection pool can be added later. Schema initialization
currently uses CREATE TABLE IF NOT EXISTS; it is not a general migration system.

## ZIP publishing

See [ZIP publishing instructions](docs/zip-publishing.md) for the example upload,
limits, storage layout, browser restrictions and publication checks.

## Version history and rollback

See [version history instructions](docs/version-history.md) for the history API,
activation request, error responses and a reproducible A -> B -> A demo.

## Web interface

See [web client instructions](docs/web-client.md) for the UI, build integration,
manual acceptance checks and client code layout.
