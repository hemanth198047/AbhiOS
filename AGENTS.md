# AbhiOS — Agent Development Guide

Canonical instructions for Claude, Cursor, and any coding agent. Prefer this file over conversation history.

## Product

**AbhiOS** — Intelligent personal life management, professional productivity, goal achievement, knowledge, and personality development OS.

Tagline: *Your Life. Your Work. Your Growth.*

Authoritative requirements: `MASTER_PRODUCT_PROMPT.md`

## Non-negotiables

1. **Product independence** — No runtime coupling to Prowosma, Projectly, AIMax, AbhiMax, AbhiKnow, TestMage, Link Vault, InterviewOS, or any other owner product.
2. **Workspace isolation** — Enforce before query/retrieval. Never filter after the fact. Wissen/Morgan-style workspaces are security boundaries, not labels.
3. **Zero paid AI by default** — App must work fully without paid AI APIs. Local/offline AI later; paid providers optional and explicit.
4. **No hardcoding** — Never hardcode the owner's name, Wissen, Morgan, or personal preferences. Workspaces and templates are configurable.
5. **Open-source-first** — Prefer mature permissive libraries (MIT/Apache/BSD). Document licenses. Ask before AGPL/copyleft with commercial impact.
6. **Commercial readiness** — Design for future monetization; do not implement payments until requested.

## Architecture (current)

| Layer | Choice | Notes |
|-------|--------|-------|
| Backend | Java 21 + Spring Boot modular monolith | REST + Flyway |
| DB | H2 (local default) / PostgreSQL (prod) | Free, easy deploy |
| Frontend | React + TypeScript + Vite | SPA |
| Auth | Local JWT | Independent of other products |
| AI | Deferred (Phase 6) | Deterministic logic first |

Details: `docs/ARCHITECTURE.md`

## Repo layout

```
backend/          Spring Boot API
frontend/         React SPA
docs/             Persistent project knowledge
scripts/          Ops scripts (Windows PowerShell + shell)
.cursor/rules/    Scoped Cursor rules
AGENTS.md         This file
CLAUDE.md         Claude pointer
SESSION_HANDOFF.md → docs/SESSION_HANDOFF.md (canonical)
```

## Development workflow

1. Read `docs/SESSION_HANDOFF.md` for exact next action.
2. Read only relevant ADRs / files for the task.
3. Implement minimal correct patches; avoid rewrites.
4. Run targeted tests (`backend`: `./gradlew test`; `frontend`: `npm test` / `npm run build`).
5. Update `docs/DEVELOPMENT_STATUS.md` and `docs/SESSION_HANDOFF.md`.
6. Commit with clear messages and **push directly to `main`** when work is done (owner preference: no PRs unless asked). Do not force-push.

## Security rules

- Authorize every workspace-scoped request by membership + policy.
- Classify sensitive data; journals/reflections never leak across workspaces.
- Validate inputs server-side. Treat imports/AI content as untrusted.
- Never commit secrets. Never bypass OAuth/SSO/MFA of third parties.

## Token optimization

- Targeted reads/searches; no full-repo dumps.
- Compact handoffs; do not paste large unchanged files into chat.
- Do not regenerate working code.
- Prefer deterministic tools for repetitive work.

## Testing

- Unit + API + workspace isolation tests are mandatory for authz features.
- Never fabricate test results or research.
- No confidential corporate data in fixtures.

## Documentation map

| Doc | Purpose |
|-----|---------|
| `docs/SESSION_HANDOFF.md` | Resume point (compact) |
| `docs/ARCHITECTURE.md` | System design |
| `docs/SECURITY_MODEL.md` | Privacy & isolation |
| `docs/IMPLEMENTATION_PLAN.md` | Phased backlog |
| `docs/FEATURE_RESEARCH_MATRIX.md` | Competitive research |
| `docs/OPEN_SOURCE_INVENTORY.md` | Reuse candidates |
| `docs/LICENSE_REVIEW.md` | License decisions |
| `docs/DEVELOPMENT_STATUS.md` | Status ledger |

## Definition of done

Workflow works end-to-end, persisted, authorized, validated, tested, documented. No fake placeholders presented as real features.
