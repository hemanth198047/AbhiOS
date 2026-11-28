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

## What works now (through Phase 9)

- Register / login (JWT) with auth rate limiting
- Workspaces with membership isolation
- Inbox, projects, tasks, Today, goals, calendar, habits, journal, growth, pro, notes, learning, life areas
- Free AI (deterministic + optional Ollama) with scoped workspace memory
- Life areas with finance/health amounts; ICS file + feed sync; optional Google/Outlook OAuth
- JSON workspace export; local H2 backup/restore scripts
- Security headers + actuator health/info; Playwright/axe smoke tests

## Documentation

| Doc | Purpose |
|-----|---------|
| `AGENTS.md` | Canonical agent/dev rules |
| `CLAUDE.md` | Claude pointer |
| `docs/SESSION_HANDOFF.md` | Resume here |
| `docs/HARDENING.md` | Phase 9 hardening checklist |
| `docs/RELEASE.md` | Build / backup / env packaging |
| `docs/ARCHITECTURE.md` | System design |
| `MASTER_PRODUCT_PROMPT.md` | Full product authority |

## License

MIT — see `LICENSE` and `THIRD_PARTY_NOTICES.md`.
