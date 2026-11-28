# SESSION HANDOFF

**Updated:** 2026-11-28 12:50 IST (Asia/Kolkata)  
**Phase:** 0 done → 1 vertical slice smoke-verified; Phase 2 not started  
**Branch:** `main` (owner preference: push directly to `main`; no PRs)

## Exact next action

1. Resume **Phase 2 GoalOS**: life domains, goals, KRs, milestones, goal–task links, prioritization.
2. (Optional) calendar basics for daily usability.

## Done this session

- Agent docs + Cursor rules + Phase 0 research/architecture/security docs
- Spring Boot modular monolith + Flyway + JWT + H2/Postgres profiles
- Migrated backend build Maven → Gradle, then **Kotlin DSL → Groovy DSL**
- React SPA: Auth, Today, Inbox, Tasks, Projects, Search, Settings/Export
- Isolation + inbox classification tests
- Windows scripts, docker-compose, README

## Key paths

- Backend: `backend/src/main/java/com/abhios/`
- Frontend: `frontend/src/`
- Migrations: `backend/src/main/resources/db/migration/`
- Rules: `AGENTS.md`, `.cursor/rules/`

## Decisions

- Stack: Java 21 / Spring Boot 4 / React+Vite / H2 default / Postgres optional (ADR 0001/0002)
- AI deferred; deterministic inbox classifier only
- AGPL OSS = inspiration only

## Tests

`cd backend && ./gradlew test` — isolation + context load  
`cd frontend && npm run build` — typecheck/bundle

## Do not

- Hardcode Wissen/Morgan/Personal as product identity
- Couple to other owner apps
- Add paid AI by default
- Rewrite the monolith into microservices
