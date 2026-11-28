# AbhiOS — Application Complete

**Version 1.3.1** — ready to declare complete for personal use and commercial self-host.

## Done

- Full product surface: Today, inbox, tasks (subtasks + recurrence), projects, goals, calendar month grid + series, habits, journal, growth, professional, notes, learning, life areas, memory, reviews, search, notifications
- Free AI (deterministic + optional Ollama) with scoped memory
- Integrations: ICS file/feed + Google/Outlook OAuth (PREMIUM + credentials)
- Commercial foundations: plans, invites, tenants, onboarding, account export/delete
- Hardening, backups, Docker Compose, Playwright a11y + authenticated smoke
- Dense professional UI density (tightened spacing for everyday use)
- Intuitive cues: quick-start rail, guided empty states, header icons, inbox badge

## Intentionally not included

| Item | Why |
|------|-----|
| Stripe / card payments | Local billing adapter is enough for self-host; PSP when you monetize |
| File attachments | Out of scope for 1.x OS core |
| Visual knowledge-graph canvas | Notes linking covers the need |

## Run

```bash
./scripts/start.sh --wait
# App: http://localhost:5173
```

`GET /actuator/info` → `abhios.version` = **1.3.1**.
