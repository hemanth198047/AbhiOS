# AbhiOS scripts

## setup vs start — which one?

| Script | When to use |
|--------|-------------|
| **setup** | **Once** after cloning, or when dependencies/tooling change. Builds backend, runs tests, `npm install`. Does **not** keep the app running. |
| **start** | **Every time** you want to run AbhiOS. Starts backend + frontend (and waits until healthy). |
| **stop** | When you want to shut the local stack down. |

Typical flow on a new machine:

1. Install **Java 21+** and **Node 22+**
2. Run **setup** once
3. Run **start** whenever you develop
4. Run **stop** when finished

`start` will also install frontend packages automatically if `frontend/node_modules` is missing, so on a clean clone you can often skip setup and just run start — setup is the fuller “verify everything builds” path.

## Windows (PowerShell)

From the repo root:

```powershell
# First time / after dependency changes
.\scripts\windows\setup.ps1

# Run the app (H2 DB, no Docker)
.\scripts\windows\start.ps1

# Optional Postgres
.\scripts\windows\start.ps1 -Postgres

# Stop (use a NEW PowerShell window if start is still waiting)
.\scripts\windows\stop.ps1
.\scripts\windows\stop.ps1 -Postgres

# Start without holding the terminal on health checks
.\scripts\windows\start.ps1 -NoWait

# Health
.\scripts\windows\healthcheck.ps1
```

**If the start window looks “stuck” / won’t take typing:** the script is only waiting for healthy ports (or Windows console Quick Edit paused it — click the window and press Escape). AbhiOS is already running in the background. Open a **new** PowerShell window and run `.\scripts\windows\stop.ps1` from the repo root. `Ctrl+C` in the start window only cancels the wait; it does not stop the app.

If execution is blocked:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

## macOS / Linux (bash)

```bash
./scripts/setup.sh      # once / refresh
./scripts/start.sh      # run app
./scripts/stop.sh       # stop
./scripts/start.sh --postgres
./scripts/stop.sh --postgres
```

## URLs

- App: http://localhost:5173  
- API: http://localhost:8080  
- Health: http://localhost:8080/actuator/health  
- Pomodoro (companion window): http://localhost:5173/pomodoro  
- Logs: `.abhios/logs/`

### Pomodoro companion

From Today or the top bar, click **Pomodoro** / the timer icon to open a separate tomato-timer window (25 / 5 / 15). Keep it beside AbhiOS while you work. State persists in the browser so the timer keeps counting even if you refresh that window.
