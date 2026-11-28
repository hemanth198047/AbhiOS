# Changelog

## 1.3.1 — 2026-11-28

- Intuitive UX: Today quick-start rail, guided empty states, page header icons
- Inbox nav badge, clearer list hierarchy, panel accents, and purposeful motion

## 1.3.0 — 2026-11-28

- Professional UI density: tighter sidebar, topbar, panels, lists, type scale
- Learning skill level-up; Growth value rank adjust
- Application declared complete for personal + self-host use

## 1.2.0 — 2026-11-28

- Subtasks and recurring tasks (next occurrence on complete)
- Recurring calendar series (materialized occurrences)
- Notes edit/pin/delete; goals KR/milestone progress; Today inline complete
- Life area reopen/delete; authenticated Playwright smoke

## 1.1.0 — 2026-11-28

- Daily-use completion: task edit/due/project/delete; calendar month grid CRUD
- Inbox triage to task/goal/note/reminder; habits pause; journal edit; project archive
- Workspace rename/archive; notifications + automation cues; writable reviews
- Search covers goals/calendar/habits/journal with navigation; ⌘K focuses search
- OAuth callback feedback on Settings

## 1.0.0 — 2026-11-28

- Phase 10 commercial foundations: FREE/PRO/PREMIUM entitlements (local billing adapter)
- Workspace invites, organization tenants, onboarding checklist
- Account-wide export and account deletion/anonymization
- Google/Outlook OAuth calendar sync; dark theme toggle
- Docker Compose multi-user packaging; product marked complete

## 0.10.0 — 2026-11-28

- Scoped workspace AI memory (CRUD + assist retrieval; exclude/expire supported)
- Life-area depth: category, amount/unit, summaries for finance/health
- Remote ICS/webcal feed sync; Google & Outlook OAuth connectors (credential-gated)
- Playwright + axe-core auth smoke (`npm run test:e2e`)

## 0.9.0 — 2026-11-28

- Phase 9 hardening: security headers, auth rate limiting, request size bounds
- Actuator health probes + `/actuator/info` product metadata
- Local backup/restore scripts for H2 data (bash + Windows)
- Accessibility: prefers-reduced-motion; auth errors announced to assistive tech
- Docs: HARDENING.md, RELEASE.md

## 0.8.1 — 2026-11-28

- Fix Settings/AI “Unexpected server error” when Flyway V11/V12 pending (restart applies migrations)
- AI free-model catalog lists installed Ollama tags; clearer exception logging
- Profile menu in top bar; sign-out returns to Sign in (Create account only for first visit)

## 0.8.0 — 2026-11-28

- Phase 8 foundation: optional `IntegrationProvider` SPI (no Abhi* product coupling)
- ICS calendar file import/export (standard .ics, no OAuth)
- Settings → Integrations: enable/disable; core calendar remains usable when disabled

## 0.7.0 — 2026-11-28

- AI Settings: free-model catalog, Ollama availability probe, auto-select best available free model
- Cross-app AI assist endpoint; Today + Life areas can ask the active free model
- Phase 7 life-area stubs: family, finance, health, spiritual, relationship, entrepreneurship

## 0.6.2 — 2026-11-28

- Windows PowerShell start/stop/setup scripts aligned with Unix scripts
- Document setup-once vs start-every-time in scripts/README.md

## 0.6.1 — 2026-11-28

- Apply AbhiOS sample design system across the app (DM Sans / DM Serif Display, ivory/paper/green/coral palette)
- Redesigned shell: fixed sidebar, AbhiOS mark, top search bar, mobile nav, dashboard Today layout

## 0.6.0 — 2026-11-28

- AI provider abstraction with default deterministic-local insights (no paid AI)
- Today page shows local insights from commitments, flashcards, and capacity

## 0.5.2 — 2026-11-28

- Unified search across tasks, notes, and commitments
- Workspace export v2 includes goals, notes, commitments, decisions, risks, values, skills, roadmaps

## 0.5.1 — 2026-11-28

- Skills tracking with current/target levels
- Learning roadmaps with milestones
- Flashcards with SM-2-inspired spaced repetition reviews

## 0.5.0 — 2026-11-28

- Second-brain notes: types, tags, search, and note-to-note links (workspace-isolated)

## 0.4.1 — 2026-11-28

- Meetings with agenda, participants, and actions that can promote to commitments
- Configurable workspace templates: Principal Architect and General professional

## 0.4.0 — 2026-11-28

- Professional workspace slice: stakeholders, commitment register, ADR-style decisions
- Risks and achievement journal
- Overdue commitments surfaced on Today

## 0.3.1 — 2026-11-28

- Personal values (ranked constitution per workspace)
- Behavioral reflections (AI-excluded by default, owner-scoped)
- Wheel of Life assessments with domain scores and average

## 0.3.0 — 2026-11-28

- Habits with daily logging and 7-day completion counts
- Private journaling (owner-scoped, AI excluded by default)

## 0.2.1 — 2026-11-28

- Calendar events (workspace-scoped) with focus/meeting/buffer types
- Capacity snapshot with overlap detection; Today schedule + overcommitment warning

## 0.2.0 — 2026-11-28

- Phase 2 GoalOS: life domains, goals, KRs, milestones, goal–task links
- Deterministic prioritization engine with explainable scores
- Today priorities + goals needing attention; daily/weekly reviews UI

## 0.1.2 — 2026-11-28

- Gradle build switched from Kotlin DSL to Groovy (`build.gradle`)

## 0.1.1 — 2026-11-28

- Backend build migrated from Maven to Gradle (`./gradlew`)

## 0.1.0 — 2026-11-28

- Phase 0: architecture, research, security docs, agent/Cursor rules
- Phase 1 vertical slice: auth, workspaces, inbox, tasks, projects, today, search, export
- Local H2 default; Postgres profile + Docker Compose DB service
- Windows PowerShell ops scripts
