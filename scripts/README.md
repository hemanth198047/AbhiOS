# AbhiOS scripts

## One command to run

**`start` builds and starts** the app. No separate setup step.

| Script | When to use |
|--------|-------------|
| **start** | Build + run AbhiOS. Returns your prompt so you can type in the **same window**. |
| **stop** | Shut everything down — run it in the **same window** after start. |
| **abhios** | Optional wrapper: `abhios.ps1 start` / `abhios.ps1 stop`. |

## Windows (PowerShell)

From the repo root:

```powershell
# Build + start (prompt comes back in THIS window)
.\scripts\windows\start.ps1

# Later, in the SAME window — stop
.\scripts\windows\stop.ps1

# Or one entrypoint
.\scripts\windows\abhios.ps1 start
.\scripts\windows\abhios.ps1 stop
```

Stay in the start window and stop with Enter:

```powershell
.\scripts\windows\start.ps1 -Stay
# Press Enter when you want to stop
```

Optional flags:

```powershell
.\scripts\windows\start.ps1 -Postgres          # Docker Postgres profile
.\scripts\windows\start.ps1 -Wait              # Wait until healthy before prompt returns
.\scripts\windows\start.ps1 -SkipBuild         # Skip bootJar (faster restart)
.\scripts\windows\start.ps1 -SkipInstall       # Skip npm install
.\scripts\windows\healthcheck.ps1
```

If execution is blocked:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

`setup.ps1` is deprecated and just forwards to `start.ps1`.

## macOS / Linux (bash)

```bash
./scripts/start.sh              # build + run, prompt returns
./scripts/stop.sh               # stop in the same terminal
./scripts/start.sh --postgres
./scripts/start.sh --stay       # press Enter to stop
./scripts/start.sh --wait       # wait for health before returning
```

## URLs

- App: http://localhost:5173  
- API: http://localhost:8080  
- Health: http://localhost:8080/actuator/health  
- Pomodoro (companion window): http://localhost:5173/pomodoro  
- Logs: `.abhios/logs/`

### Pomodoro companion

From Today or the top bar, click **Pomodoro** / the timer icon to open a separate tomato-timer window (25 / 5 / 15). Keep it beside AbhiOS while you work. State persists in the browser so the timer keeps counting even if you refresh that window.
