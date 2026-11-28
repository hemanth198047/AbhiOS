# AbhiOS 1.1 — Complete

AbhiOS phases **0–10** plus daily-use depth are implemented for personal use and commercial self-host readiness.

## Product surface

- Auth, workspaces (rename/archive), isolation, Today, inbox triage, tasks, projects, goals
- Calendar **month grid** with create/edit/delete
- Habits (pause/resume), journal edit, growth, professional, notes, learning, life areas
- Free AI + scoped workspace memory
- Search across tasks/notes/goals/calendar/habits/journal/commitments with navigation
- Notifications + automation cues (overdue, habits, inbox backlog, goals without tasks)
- Writable daily/weekly reviews (saved to journal)
- Integrations: ICS file, remote feed, Google/Outlook OAuth (PREMIUM + credentials)
- Hardening, backups, actuator, Playwright/axe smoke
- Commercial: plans/entitlements, invites, tenants, onboarding, account export/delete
- Packaging: H2 local, Postgres profile, Docker Compose multi-user stack

## What is intentionally adapter-based

- **Billing:** `LocalBillingProvider` — no Stripe/card charges unless you add a PSP adapter later
- **OAuth calendars:** require your own Google/Azure client credentials
- **Legal compliance:** DPDP/GDPR tools (export/delete) are present; formal certification is out of band

## Run

```bash
./scripts/start.sh --wait
# Multi-user Postgres:
docker compose up -d db
./scripts/start.sh --postgres --wait
```

Version: **1.1.0** (`GET /actuator/info`).
