---
version: 1
slug: "web-src-jsmain-resources-index-html"
primary_target: "web/src/jsMain/resources/index.html"
related_targets: ["web/src/jsMain/resources/styles.css","web/src/jsMain/kotlin/ru/serggrad/platform/web/Main.kt"]
---

# Dashboard

Mode: Operate. Route: /. Russian interface for project creation, ZIP publication
and selecting an existing deployment. All displayed projects come from the API.

## Direction contract

THESIS: Keep the live publication and its history together so the user sees the
result of an upload or rollback without switching screens.

OWN-WORLD: Dark blue surfaces, a pale blue action accent, green active-version
labels and compact system typography. Monospace is reserved for IDs and URLs.

STORY: Choose a project, inspect its live link, upload an archive, or confirm an
older version as active. Do not invent infrastructure health or usage metrics.

FIRST VIEWPORT: A 284px project rail on desktop. The workspace leads with the
project identity, then publication, upload and history. On narrow screens the
rail becomes a top section. The active row and label move together after activation.

FORM: Journal of publications, assigned index 5, seed:b18ba46c2d67f1b8.
The remote catalog was unavailable. The user explicitly approved the dark panel,
blue accent, left project list and right publication/upload/history workspace.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
