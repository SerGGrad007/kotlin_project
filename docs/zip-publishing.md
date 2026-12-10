# ZIP publishing: step 3

## Run

Use the database and startup commands from README. The same `:backend:run` command
now starts two servers in one JVM:

- http://localhost:8080 serves the management API.
- http://localhost:8081 serves published files. It has no management API routes.

The backend creates the additional database tables without removing existing
projects. Gradle's run task sets the working directory to the repository root,
so default storage is `<repository>/data`. When using an IDE run configuration
or the installed application scripts, set the working directory explicitly or
use an absolute DATA_DIR. Keep the same DATA_DIR across restarts.

## Publish the example

Keep the backend running. In another PowerShell window:

```powershell
cd "C:\Users\Developer\kotlin_project"
$project = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/projects" -ContentType "application/json" -Body '{"name":"ZIP demo"}'
$zipPath = Join-Path $env:TEMP "kotlin-demo-site.zip"
Compress-Archive -Path .\examples\site\* -DestinationPath $zipPath -Force
$publication = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/projects/$($project.id)/deployments" -ContentType "application/zip" -InFile $zipPath
$publication | ConvertTo-Json -Depth 5
Start-Process $publication.url
```

The page should show the example design. Click its button to check the JavaScript
module. A successful response is HTTP 201 and contains `deployment` (id,
projectId, createdAt, fileCount, totalBytes) and `url`.

Fetch the current publication:

```powershell
Invoke-RestMethod "http://localhost:8080/api/projects/$($project.id)/publication"
```

Stop and restart the backend, then open the same URL. It must still serve the site.
Upload another valid ZIP to the same project: the same URL serves the new site.
An invalid ZIP must return an error and leave the previous publication unchanged.

## API

| Request | Purpose |
| --- | --- |
| POST /api/projects/{id}/deployments | Upload raw ZIP bytes, Content-Type: application/zip |
| GET /api/projects/{id}/publication | Active deployment metadata and website URL |
| GET /sites/{id}/ on SITE_PORT | Active website's index.html |
| GET /sites/{id}/{path} on SITE_PORT | An asset, page, or directory index.html |

Upload uses a raw request body, not multipart/form-data. The client must set the
ZIP content type; a filename extension alone is insufficient. Kotlin/JS can
send a selected File as this request body in a later step.

| Upload failure | HTTP status / code |
| --- | --- |
| Invalid project ID | 400 / INVALID_ID |
| Unknown project | 404 / PROJECT_NOT_FOUND |
| Invalid ZIP, unsafe paths, missing index | 400 / INVALID_ZIP |
| Compressed/expanded size or entry count limit | 413 / UPLOAD_LIMIT_EXCEEDED |
| Wrong content type | 415 / UNSUPPORTED_MEDIA_TYPE |
| Two uploads already processing | 429 / UPLOAD_BUSY |
| No current publication (including unknown project) | 404 / NOT_PUBLISHED |

## Archive rules

- Exact lowercase `index.html` at archive root, not inside a wrapping folder.
- At most 10 MiB of ZIP bytes, 50 MiB of expanded file data, 1000 entries
  (including explicit directories); at most two uploads processed concurrently.
- Actual read bytes are counted, not just values declared in headers.
- ZIP entry backslashes are converted to forward slashes before validation.
  Asset URLs still use forward slashes.
- No absolute paths, `..`, Windows device names, duplicate normalized paths
  or paths that conflict only by letter case. Names must be portable between
  Windows and Linux. Symbolic links are never created from ZIP metadata.
- CRC and expanded size are checked per file. Corrupt or encrypted archives fail.
- HTML/CSS/JS and static assets only: no npm build, server scripts or commands
  are executed. This step does not support uploading Vite source code.
- Use relative asset URLs such as `assets/app.js`, not `/assets/app.js`, because
  the site lives under `/sites/{id}/`. SPA fallback routing is not yet implemented.

## Storage and failure behavior

`data/staging` holds in-progress uploads. A valid archive is moved to a fresh,
immutable `data/deployments/{deploymentId}` directory. PostgreSQL then inserts
deployment metadata and changes the active pointer in one transaction.
The same project's publication transactions lock its project row, so concurrent
uploads cannot partially overwrite each other's publication data. The last
committed publication becomes active.

Validation failure cleans its staging directory. Old successful deployments
remain available through the [history and rollback API](version-history.md). If a database commit fails
or its acknowledgement is lost, the final directory is retained: deleting it
could break a transaction that actually committed. Such failures (or a process
crash) may leave unused directories; automatic garbage collection is not yet
implemented. Active sites are selected through PostgreSQL, never by scanning
storage folders. Backup both the database volume and DATA_DIR.

## Browser behavior and current scope

The publishing port is a separate origin from the API. Uploaded pages also get
`Content-Security-Policy: sandbox allow-scripts`: scripts can run, while forms,
popups, localStorage and service workers are restricted. Static assets have
wildcard CORS so JS modules can load from the sandbox's opaque origin. The
management API does not enable CORS. This is a local prototype; before public
multi-user hosting, add authentication and a separate publishing domain with
appropriate per-site isolation and HTTPS.

Missing files return 404, directories are not listed, and path traversal cannot
read files outside the selected deployment. Active URLs use `Cache-Control:
no-store` so a reload can retrieve the current publication.

## Verify before committing

```powershell
.\gradlew.bat :backend:build
.\gradlew.bat :backend:databaseTest
```

Automated tests cover extraction, path checks, archive limits, malformed archives,
HTTP upload and file responses, replacement and failure preservation. PostgreSQL
tests use isolated temporary schemas and check persistent metadata and transaction
rollback. The manual browser check additionally validates CSS and JavaScript.
