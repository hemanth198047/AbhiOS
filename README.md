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

## What works now (Phase 1 vertical slice)

- Register / login (JWT)
- Configurable workspaces with membership isolation
- Inbox capture with deterministic NLP (no paid AI)
- Projects & tasks
- Today view (due / overdue / inbox count)
- Workspace-scoped search
- JSON workspace export

## Documentation

| Doc | Purpose |
|-----|---------|
| `AGENTS.md` | Canonical agent/dev rules |
| `CLAUDE.md` | Claude pointer |
| `docs/SESSION_HANDOFF.md` | Resume here |
| `docs/ARCHITECTURE.md` | System design |
| `MASTER_PRODUCT_PROMPT.md` | Full product authority |

## License

MIT — see `LICENSE` and `THIRD_PARTY_NOTICES.md`.
