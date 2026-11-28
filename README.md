# AbhiOS

**Your Life. Your Work. Your Growth.**

Intelligent personal life management, professional productivity, goal achievement, knowledge, and personality development — as an independent personal operating system.

## Quick start (local, free)

Requirements: **Java 21**, **Node.js 22+**. PostgreSQL/Docker optional.

**setup vs start:** run **setup once** (clone / dependency refresh). Run **start** whenever you want the app up. Details: [`scripts/README.md`](scripts/README.md).

### Windows (PowerShell)

```powershell
.\scripts\windows\setup.ps1    # once
.\scripts\windows\start.ps1    # every time you run AbhiOS
.\scripts\windows\stop.ps1
# Optional Postgres:
.\scripts\windows\start.ps1 -Postgres
```

### macOS / Linux

```bash
./scripts/setup.sh             # once
./scripts/start.sh             # every time you run AbhiOS
./scripts/stop.sh
# Optional Postgres:
./scripts/start.sh --postgres
```

- App: http://localhost:5173  
- API: http://localhost:8080  
- Health: http://localhost:8080/actuator/health  
- Logs: `.abhios/logs/`

Default DB is **H2** under `backend/data` (no Docker).

## Status: **1.1 complete** (Phases 0–10 + daily-use depth)

- Register / login (JWT) with auth rate limiting
- Workspaces with membership isolation + invites; optional org tenants
- Inbox, projects, tasks, Today, goals, calendar, habits, journal, growth, pro, notes, learning, life areas
- Free AI (deterministic + optional Ollama) with scoped workspace memory
- ICS file + feed sync; Google/Outlook OAuth sync (PREMIUM + credentials)
- Plans/entitlements (local billing), onboarding, account export/delete
- Hardening, backups, Docker Compose Postgres stack, Playwright/axe smoke

See [`docs/COMPLETE.md`](docs/COMPLETE.md).

## Documentation

| Doc | Purpose |
|-----|---------|
| `docs/COMPLETE.md` | 1.0 completion summary |
| `AGENTS.md` | Canonical agent/dev rules |
| `docs/SESSION_HANDOFF.md` | Resume here |
| `docs/HARDENING.md` | Hardening checklist |
| `docs/RELEASE.md` | Build / backup / env packaging |
| `docs/ARCHITECTURE.md` | System design |
| `MASTER_PRODUCT_PROMPT.md` | Full product authority |

## License

MIT — see `LICENSE` and `THIRD_PARTY_NOTICES.md`.
