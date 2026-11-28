# Release packaging (local)

## Version

Current product version: **1.3.0** — declared complete for personal + self-host use.

Reported at `GET /actuator/info` under `abhios.version`.

## Build artifacts

```bash
# Backend fat JAR
cd backend && ./gradlew bootJar
# → backend/build/libs/abhios-backend-0.0.1-SNAPSHOT.jar

# Frontend static assets
cd frontend && npm ci && npm run build
# → frontend/dist/
```

## Local run (recommended)

```bash
./scripts/start.sh --wait
./scripts/stop.sh
```

## Backup before upgrade

```bash
./scripts/stop.sh
./scripts/backup.sh
./scripts/start.sh --wait
```

Restore:

```bash
./scripts/stop.sh
./scripts/restore.sh .abhios/backups/abhios-<timestamp>
./scripts/start.sh --wait
```

## Environment (shared / semi-prod host)

| Variable | Purpose |
|----------|---------|
| `ABHIOS_JWT_SECRET` | Required strong secret (≥32 chars) |
| `ABHIOS_CORS_ORIGINS` | Comma-separated UI origins |
| `ABHIOS_AUTH_RATE_LIMIT_MAX` | Auth attempts per window (default 30) |
| `ABHIOS_AUTH_RATE_LIMIT_WINDOW_MS` | Window length (default 60000) |
| `ABHIOS_OLLAMA_BASE_URL` | Optional local LLM |
| `ABHIOS_GOOGLE_CLIENT_ID` / `SECRET` | Optional Google Calendar OAuth |
| `ABHIOS_OUTLOOK_CLIENT_ID` / `SECRET` | Optional Outlook Calendar OAuth |
| `ABHIOS_PUBLIC_APP_BASE` | Post-OAuth redirect to UI (default `http://127.0.0.1:5173`) |

## Out of scope

Commercial hosted packaging, entitlements, and multi-tenant ops remain Phase 10.
