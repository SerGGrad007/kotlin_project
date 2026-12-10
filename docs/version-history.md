# Version history and rollback: step 4

This step uses the existing deployments and project_publications tables.
No database reset or schema change is required. Previously uploaded versions
appear in the history, provided you keep the same PostgreSQL database.
Their files must remain in the same DATA_DIR for activation to succeed.

## API

| Request | Result |
| --- | --- |
| GET /api/projects/{id}/deployments | 200: array of versions, newest upload first |
| PUT /api/projects/{id}/publication | 200: selected deployment and unchanged website URL |

Activation requires Content-Type: application/json and a body:

```json
{"deploymentId":"UUID of the chosen version"}
```

Each history item has `id`, `projectId`, `createdAt`, `fileCount`, `totalBytes`
and `isActive`. The history query reads the metadata and active pointer in one
SQL statement. Order is created_at DESC, then id DESC to break timestamp ties.
An existing project without uploads returns `[]`; an unknown project returns 404.
Failed ZIP uploads are not versions and do not appear in the history.

Rollback changes only the active pointer. It does not create a deployment, copy
files or change the upload timestamp. Repeating the same activation is safe and
returns the same publication, without adding history records. A later successful
ZIP upload becomes active normally. History order remains upload order after rollback.

## Checks and errors

| Failure | Status / JSON code |
| --- | --- |
| Malformed project UUID | 400 / INVALID_ID |
| Malformed deployment UUID | 400 / INVALID_DEPLOYMENT_ID |
| Invalid JSON or missing deploymentId | 400 / INVALID_REQUEST |
| Wrong content type | 415 / UNSUPPORTED_MEDIA_TYPE |
| Unknown project | 404 / PROJECT_NOT_FOUND |
| Unknown version or version belonging to another project | 404 / DEPLOYMENT_NOT_FOUND |
| Missing/incomplete local files | 409 / DEPLOYMENT_FILES_UNAVAILABLE |

Before activation, the service checks the deployment directory, index.html,
readability, file count and total file size. Symbolic links are rejected. This
detects missing/truncated files but is not a cryptographic integrity check:
same-size manual edits are not detected. Treat deployment directories as immutable;
do not edit or remove their files while the backend runs.

The SQL transaction locks the project's row using the same FOR UPDATE lock as
ZIP publication and rechecks that the selected version belongs to the project.
Concurrent upload/activation operations serialize at this lock; the last committed
operation becomes active. Existing in-flight file requests can finish with the
version they had already selected. Reload the page after switching.

## Manual demo: A -> B -> A

Apply the patch, run the usual build and databaseTest checks, then start the backend.
In a second PowerShell window, create a project and temporary example files:

```powershell
$baseUrl = "http://localhost:8080"
$project = Invoke-RestMethod -Method Post -Uri "$baseUrl/api/projects" -ContentType "application/json" -Body '{"name":"Rollback demo"}'
$demoDir = Join-Path $env:TEMP ("kotlin-versions-" + [guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $demoDir | Out-Null
$indexPath = Join-Path $demoDir "index.html"
$zipPath = Join-Path $demoDir "site.zip"
```

Publish A:

```powershell
Set-Content -LiteralPath $indexPath -Encoding utf8 -Value '<!doctype html><meta charset="utf-8"><h1>Version A</h1>'
Compress-Archive -Path $indexPath -DestinationPath $zipPath -Force
$v1 = Invoke-RestMethod -Method Post -Uri "$baseUrl/api/projects/$($project.id)/deployments" -ContentType "application/zip" -InFile $zipPath
```

Publish B to the same project:

```powershell
Set-Content -LiteralPath $indexPath -Encoding utf8 -Value '<!doctype html><meta charset="utf-8"><h1>Version B</h1>'
Compress-Archive -Path $indexPath -DestinationPath $zipPath -Force
$v2 = Invoke-RestMethod -Method Post -Uri "$baseUrl/api/projects/$($project.id)/deployments" -ContentType "application/zip" -InFile $zipPath
Start-Process $v2.url
```

The page shows Version B. List the two versions:

```powershell
$history = Invoke-RestMethod "$baseUrl/api/projects/$($project.id)/deployments"
$history | Format-Table id, createdAt, fileCount, totalBytes, isActive
```

Activate A by the ID returned by its upload (not the project ID):

```powershell
$body = @{ deploymentId = $v1.deployment.id } | ConvertTo-Json
$rollback = Invoke-RestMethod -Method Put -Uri "$baseUrl/api/projects/$($project.id)/publication" -ContentType "application/json" -Body $body
Start-Process $rollback.url
Invoke-RestMethod "$baseUrl/api/projects/$($project.id)/deployments" | Format-Table id, isActive
```

The same website URL now shows Version A. There are still two versions, with A
active. Repeat the PUT request: it must still be two versions. Stop/restart the
backend and reload the page to verify that the choice persists.

## Automated checks

```powershell
.\gradlew.bat :backend:build
.\gradlew.bat :backend:databaseTest
```

API tests cover history, rollback, restored file responses, idempotent activation,
invalid IDs and bodies, unknown projects, cross-project selection, and missing
assets. Storage tests check missing index.html and truncated assets. PostgreSQL
tests check persisted activation, stable history, ownership checks and a new
upload after rollback. Database tests use temporary isolated schemas.

The history is currently unpaginated and there is no deployment deletion API.
The web client will use these endpoints in the next step.
