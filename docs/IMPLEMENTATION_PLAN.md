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
- [x] Scoped workspace AI memory (inspect / edit / delete / exclude)

## Phase 7 — Extended life management

- [x] Life area items API + UI: family, finance, health, spiritual, relationship, entrepreneurship
- [x] Depth fields: category, amount/unit, due/recorded; area summary totals

## Phase 8 — Optional integrations

- [x] `IntegrationProvider` SPI (optional, removable, no Abhi* product coupling)
- [x] ICS calendar file import/export (RFC 5545 subset, no OAuth)
- [x] Remote ICS / webcal feed sync
- [x] Google + Outlook OAuth connectors (activate when client credentials are set)
- [x] Settings → Integrations enable/disable; disable does not break core calendar

## Phase 9 — Product hardening

- [x] Security response headers + auth rate limiting
- [x] Request size bounds; actuator health/info
- [x] Backup / restore scripts (H2 local data)
- [x] Accessibility polish (reduced-motion, auth alerts)
- [x] HardeningIT + RELEASE / HARDENING docs
- [x] Playwright + axe smoke (`frontend` `npm run test:e2e`)

## Phase 10 — Commercial expansion

- [ ] Multi-user commercial hosting, entitlements, billing — **only when explicitly authorized**

## Immediate next

- Phase 10 commercial packaging when authorized
- Deeper OAuth event sync pull when credentials are available in an environment
