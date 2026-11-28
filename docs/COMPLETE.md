# AbhiOS 1.0 — Complete

AbhiOS phases **0–10** are implemented for personal use and commercial self-host readiness.

## Product surface

- Auth, workspaces, isolation, Today, inbox, tasks, projects, goals, calendar, habits, journal
- Growth, professional, notes, learning, life areas (with finance/health depth)
- Free AI (deterministic + optional Ollama) + scoped workspace memory
- Integrations: ICS file, remote feed, Google/Outlook OAuth (PREMIUM + credentials)
- Hardening: headers, auth rate limits, backups, actuator, Playwright/axe smoke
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

Version: **1.0.0** (`GET /actuator/info`).
