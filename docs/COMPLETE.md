# AbhiOS 1.2 — Complete

AbhiOS phases **0–10** plus daily-use depth and remaining product polish are implemented.

## Product surface

- Auth, workspaces (rename/archive), isolation, Today (inline complete), inbox triage
- Tasks with due/project/status, **subtasks**, **recurrence** (spawn next on complete)
- Calendar **month grid** + CRUD + **recurring series** (materialized occurrences)
- Habits, journal, goals (KR/milestone progress), projects, notes (edit/pin/delete/link)
- Life areas with reopen/delete; growth, professional, learning, memory
- Free AI + scoped workspace memory
- Search with navigation; notifications + automation cues; writable reviews
- Integrations: ICS, feeds, Google/Outlook OAuth (PREMIUM + credentials)
- Commercial: plans, invites, tenants, onboarding, account export/delete
- Hardening, backups, Docker Compose, Playwright auth + a11y smoke

## Intentionally adapter-based / out of band

- **Billing:** local adapter only (no Stripe until requested)
- **OAuth calendars:** your own client credentials
- **Attachments / full knowledge graph UI:** link graph is sufficient for 1.2; file attachments deferred

## Run

```bash
./scripts/start.sh --wait
```

Version: **1.2.0** (`GET /actuator/info`).
