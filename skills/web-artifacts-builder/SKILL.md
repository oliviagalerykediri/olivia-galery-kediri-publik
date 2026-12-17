---
name: web-artifacts-builder
description: Suite of tools for creating elaborate, multi-component web artifacts in Muse using modern frontend web technologies (React, Tailwind CSS, shadcn/ui). Use for complex Muse Spaces, in-chat HTML widgets, or fullstack artifacts requiring state management, routing, or shadcn/ui components, not for simple single-file pages.
license: Complete terms in LICENSE.txt
---

# Web Artifacts Builder (Muse)

> Adapted for Muse from anthropics/skills (web-artifacts-builder) on 2026-11-22. What changed: the build target is Muse's own artifact system (Spaces, in-chat HTML widgets, and fullstack artifacts) instead of claude.ai artifacts, and the original init and bundling shell scripts are replaced by Muse's artifact tools. The React, Tailwind CSS, and shadcn/ui component know-how is unchanged.

To build powerful web artifacts in Muse, follow these steps:
1. Choose the right Muse artifact kind (below)
2. Build the artifact with Muse's artifact tools, applying the component know-how in this skill
3. Verify it renders and behaves correctly
4. Share the finished artifact with the user

**Stack**: React + TypeScript + Tailwind CSS + shadcn/ui components, delivered through Muse's artifact tooling

## Choosing the Muse Artifact Kind

- **In-chat HTML widget**: a compact interactive fragment inside a chat reply (a picker, a small card, a chart, a local preview). Keep it small and self-contained. Widget state goes through the widget state bridge (`window.hatchWidget.getState` / `setState`), never browser storage.
- **Space (web artifact)**: a page or app the user keeps, revisits, and opens by link from their Library. Use for dashboards, trackers, planners, and anything with lasting value.
- **Fullstack artifact**: a Space with server-side storage and actions. Required whenever the user saves input (labels, edits, preferences, records), because static artifacts cannot persist anything the user enters. Explain the tradeoff (shareable static page vs private app with storage) when a request implies both viewing and saving.

## Design & Style Guidelines

VERY IMPORTANT: To avoid what is often referred to as "AI slop", avoid using excessive centered layouts, purple gradients, uniform rounded corners, and Inter font.

Make artifacts theme-aware: they render on light and dark backgrounds, so drive neutral surfaces, text, and borders from the theme variables the artifact shell provides rather than hard-coding a light palette.

## Quick Start

### Step 1: Decide the Shape

Pick the artifact kind above, then plan the component structure before building: the main views, the shared components, where state lives (widget bridge for widgets, server-side actions for fullstack artifacts), and which shadcn/ui components cover the UI needs (buttons, dialogs, tables, forms, tabs, toasts).

### Step 2: Build the Artifact

Build with Muse's artifact tools rather than a local bundling pipeline:

- Compose the UI from React components with Tailwind utility classes and shadcn/ui primitives, using the `@/` style component organization the shadcn ecosystem assumes.
- Keep state management explicit: local component state for ephemeral UI, the widget state bridge for widget persistence, and declared server actions for fullstack data.
- For data changes on an existing artifact, go through its declared actions or an edit, and re-read the result through the artifact's own inspection rather than touching its storage directly.

### Step 3: Verify

Check the built artifact the way the user will see it: it renders without overflow at chat width (for widgets) or page width (for Spaces), interactive controls respond, and saved state survives a reload where persistence was promised.

### Step 4: Share with the User

Present the finished artifact in the conversation so the user can open it. For Spaces, it also lives in their Library for later visits.

### Step 5: Testing/Visualizing (Optional)

Note: This is a completely optional step. Only perform if necessary or requested.

To test or visualize the artifact beyond the build check, use the available browser or inspection tools. In general, avoid heavy testing upfront as it adds latency between the request and when the finished artifact can be seen. Test later, after presenting the artifact, if requested or if issues arise.

## Reference

- **shadcn/ui components**: https://ui.shadcn.com/docs/components