# AbhiOS Architecture

## Decision summary

Modular monolith: **Java 21 + Spring Boot 4**, **React/Vite** SPA, **H2 (dev) / PostgreSQL (prod)**.

Rationale: free, easy local deploy, commercial-ready later, matches preferred stack in `MASTER_PRODUCT_PROMPT.md`.

## Runtime topology

```
Browser (React SPA :5173)
    │  REST /api/v1
    ▼
Spring Boot modular monolith (:8080)
    │
    ▼
H2 file DB (default)  or  PostgreSQL (profile: postgres)
```

No Redis, message broker, or microservices in Phase 0–1.

## Modules (packages)

| Package | Responsibility |
|---------|----------------|
| `domain.user` | Accounts, credentials |
| `domain.workspace` | Workspaces, membership, isolation |
| `domain.project` | Projects within workspace |
| `domain.task` | Tasks, status, priority |
| `domain.inbox` | Universal capture / clarify |
| `security` | JWT auth filter |
| `api.*` | REST controllers + DTOs |
| `service` | Application services + authz |

Future pillars (LifeOS, GoalOS, …) map to packages inside the same deployable.

## Security boundaries

- Every workspace-scoped row carries `workspace_id`.
- Membership checked in service layer before read/write.
- Unified Today view returns only items the user owns within selected workspaces (explicit allow-list later).

## Data ownership

`User` → owns `Workspace` (creator) and `WorkspaceMember` rows → owns `Project` / `Task` / `InboxItem` scoped by workspace.

## AI (deferred)

Provider abstraction planned for Phase 6. Deterministic NLP heuristics for inbox classification ship first (zero cost).

## Deployment

- Dev: `./mvnw spring-boot:run` + `npm run dev` (H2 file `./data/abhios`)
- Prod-ish: Docker Compose with Postgres (when Docker available)
- Windows scripts under `scripts/windows/`

## ADRs

- `docs/adr/0001-stack-selection.md`
- `docs/adr/0002-h2-default-postgres-prod.md`
