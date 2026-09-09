# Design - Yuan Power Health Platform

This file locks the visual system for user-facing app pages.

## Genre

Modern-minimal health workbench. Calm, factual, and action-led.

## Macrostructure family

- App pages: Workbench. Current state first, one primary next action, supporting records, then utilities.
- Content pages: Long document with compact section headers and flat information groups.

## Theme

- Paper: green-tinted near-white background.
- Surface: lightly tinted panels; pure white is reserved for controls that require contrast.
- Ink: near-black with muted green-grey secondary text.
- Accent: brand teal, used for active state and primary action only.
- Status colours: semantic and restrained; never decorative.

## Typography

- Display: system sans-serif, bold, normal style, used only for page-level identity.
- Body: system sans-serif, regular to semibold; hierarchy comes from size, weight, and space rather than decorative faces.
- Health numbers: sans-serif with explicit units and provenance.
- Letter spacing: zero on display and headings.

## Spacing And Shape

- Use the existing 4-point `UiTokens` scale.
- Page sections use 20-24 dp vertical separation.
- Redesigned page panels use 14 dp radii. Pill shapes are reserved for statuses.
- Avoid nested cards and decorative circles.

## Motion

- One short page entrance at most.
- Navigation feedback uses a 160 ms non-overshooting tween.
- Health values do not animate unless the animation explains a real state change.

## Health Information Rules

- Never present demo or hard-coded values as an individual's health result.
- Every score, trend, change, or recommendation must have a source and observation period.
- Missing records produce an explicit empty state and a useful next action.
- Clinical information outranks engagement, commerce, and acquisition metadata.

## Component Voice

- Primary actions are full-width or dominant text rows, not equal-weight tile grids.
- Secondary tools use compact rows separated by rules.
- Icons support labels; they do not create decorative feature tiles.
