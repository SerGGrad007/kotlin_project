---
name: Publication dashboard
description: Dark management interface for static website projects
colors:
  background: "#101820"
  sidebar: "#14202c"
  surface: "#17232f"
  hover: "#213345"
  border: "#304357"
  text: "#e6edf5"
  muted: "#a4b5c6"
  primary: "#8ab4ff"
  primary-ink: "#12233d"
  selected: "#213b59"
  success: "#91d8b5"
  success-surface: "#17362d"
  error: "#ffb1b8"
  error-surface: "#39232c"
typography:
  body:
    fontFamily: '"Segoe UI", system-ui, sans-serif'
    fontSize: "1rem"
    lineHeight: 1.5
  title:
    fontFamily: '"Segoe UI", system-ui, sans-serif'
    fontSize: "1.75rem"
    fontWeight: 650
    lineHeight: 1.25
    letterSpacing: "-0.025em"
rounded:
  control: "8px"
  panel: "12px"
spacing:
  small: "8px"
  medium: "16px"
  large: "24px"
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.primary-ink}"
    rounded: "{rounded.control}"
    padding: "8px 15px"
---

## Overview

The user chose a dark developer-tool interface. Keep project identity, publication
and version history legible. This record describes the implemented HTML and CSS;
it is not evidence that the Kotlin/JS runtime has passed browser acceptance.

## Colors

Blue identifies actions and project selection. Green marks the active publication,
always accompanied by a text label. Errors use their own text and surface roles.

## Typography

Use the system UI stack for controls and prose. Reserve Cascadia Code or Consolas
for IDs, URLs and filenames. Dates and sizes use tabular numbers. Text is at least
12px; primary content uses larger sizes.

## Layout

Desktop has a 284px project rail and a flexible workspace. At 1150px the rail
narrows and the publication link stacks above its actions. At 760px the project
rail becomes a top section. Version tables scroll horizontally within their region.

## Elevation & Depth

Separate areas with surface colors and thin borders. No decorative shadows or glow.

## Shapes

Controls use the control radius; the upload area and empty history use the panel
radius. Badges are compact rounded labels, not full-width containers.

## Components

Keep the same button vocabulary across creation, upload and activation. Disabled
controls retain their labels. Focus uses a two-pixel blue outline. Upload progress
distinguishes transfer from server processing. Version activation uses a native dialog.

## Do's and Don'ts

- Show real API data and actionable errors.
- Preserve visible keyboard focus after replacing interactive content.
- Put long URLs and names in wrapping containers.
- Respect reduced-motion preferences.
- Do not embed uploaded site HTML into this document.
- Do not add decorative metrics, mock projects or unavailable feature buttons.
