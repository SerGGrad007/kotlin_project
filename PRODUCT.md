# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

Kotlin/JS web client, Kotlin/Ktor backend, PostgreSQL, local site files.

## Users

Developers publishing a static website from a ZIP and selecting its active version.
The first delivery is a local course-project prototype demonstrated by its author.

## Product Purpose

Create a project, upload a static site, open its publication and restore an earlier
version without uploading the same files again.

## Capabilities and Constraints

The backend already stores projects and deployment history. ZIP uploads become
active immediately. Archives need index.html at their root. Current limits are
10 MiB compressed, 50 MiB expanded and 1000 entries. Names can repeat.
The prototype has no authentication and binds to localhost. Published sites use
a different port from the management UI. Android, AI generation and public HTTPS
are subsequent stages, not controls to simulate in this interface.

## Brand Commitments

The user chose a dark interface in the style of developer tools. Product naming
is undecided; use the neutral label "Проекты". Interface language is Russian.

## Evidence on Hand

Real API contracts and examples/site. No customers, usage metrics or performance
claims are available. The UI displays server data, never invented projects.

## Product Principles

Make publication and the active version clear. Keep errors actionable. Preserve
project identity across refreshes. Explain implementation in accompanying prose,
not comments in source code.
