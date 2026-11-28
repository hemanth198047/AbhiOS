# Implementation Plan

## Phase 0–5

- [x] Discovery, vertical slice, GoalOS, calendar/capacity
- [x] Growth: habits, journal, values, reflections, Wheel of Life
- [x] Professional: stakeholders, commitments, decisions, risks, achievements, meetings, templates
- [x] Knowledge: notes/links, skills, roadmaps, flashcards
- [x] Hardening: unified search; export v2

## Phase 6 — AI intelligence

- [x] Provider abstraction (`AiProvider`)
- [x] Deterministic local insights (default, unpaid)
- [x] AI Settings: free-model catalog, availability probe, auto-select
- [x] Optional local LLM via Ollama (free models only; graceful fallback)
- [x] Cross-app assist endpoint (`/ai/assist`) used from Today + Life areas
- [ ] Scoped memory beyond deterministic signals (later)

## Phase 7 — Extended life management (stubs)

- [x] Life area items API + UI: family, finance, health, spiritual, relationship, entrepreneurship
- [ ] Deeper domain workflows (budgets, health metrics, etc.) when requested

## Phase 8 — Optional integrations (foundation)

- [x] `IntegrationProvider` SPI (optional, removable, no Abhi* product coupling)
- [x] ICS calendar file import/export (RFC 5545 subset, no OAuth)
- [x] Settings → Integrations enable/disable; disable does not break core calendar
- [ ] OAuth calendar providers (Google/Outlook) when requested

## Immediate next

- Phase 9 hardening, Phase 7 depth, scoped AI memory, or OAuth calendars when requested
