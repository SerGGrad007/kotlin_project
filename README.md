# kotlin_project

Course project: a platform for publishing static websites.

## Current stage

The repository currently contains a Kotlin/Ktor backend foundation.
`GET /health` returns HTTP 200 with the text `OK`.
Project management, ZIP publishing, version history, the Kotlin/JS web client,
the Android client and AI landing-page generation will be added in later stages.

## Requirements

- JDK 21 (set JAVA_HOME to its installation directory).
- Internet access for the first Gradle and dependency download.

The Gradle Wrapper is included; a separate Gradle installation is not required.

## Build and run (Windows PowerShell)

```powershell
.\gradlew.bat :backend:build
.\gradlew.bat :backend:run
```

Open http://localhost:8080/health in a browser. Expected response: `OK`.
Press Ctrl+C in the terminal to stop the server.
The root URL `/` has no handler yet and returns 404.

On Linux/macOS, use `./gradlew` instead of `.\gradlew.bat`.

## Configuration

| Environment variable | Default | Purpose |
| --- | --- | --- |
| HOST | 127.0.0.1 | Network interface to listen on |
| PORT | 8080 | HTTP port (1–65535) |

The default server is available only on the local computer.
For example, to change the port in PowerShell before starting the server:

```powershell
$env:PORT = "8081"
.\gradlew.bat :backend:run
```

## Repository structure

- `backend/`: Kotlin/JVM server.
- `gradle/wrapper/`, `gradlew`, `gradlew.bat`: reproducible Gradle launcher.
- `settings.gradle.kts`: repositories and included modules.
- `build.gradle.kts`: shared Kotlin plugin version.

This foundation does not yet include automated application tests.
