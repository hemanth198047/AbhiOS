# Known Issues

1. JWT secret default is development-only — must set `ABHIOS_JWT_SECRET` for any shared deployment.
2. H2 file DB is single-process; use Postgres for multi-instance.
3. Inbox classifier is English-heuristic only; timezone fixed to Asia/Kolkata for suggestions.
4. Calendar is list/ICS-based; rich calendar grid UI still limited.
5. Windows PowerShell scripts not executed in this Linux cloud agent.
6. Dark theme tokens exist; UI currently forces light via `data-theme="light"`.
7. Auth rate limit is in-memory per process (not shared across replicas).
