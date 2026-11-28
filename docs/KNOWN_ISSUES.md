# Known Issues

1. JWT secret default is development-only — must set `ABHIOS_JWT_SECRET` for any shared deployment.
2. H2 file DB is single-process; use Postgres (`docker compose up -d db` + `--postgres`) for multi-instance.
3. Inbox classifier is English-heuristic only; timezone fixed to Asia/Kolkata for suggestions.
4. Recurring calendar series materializes a fixed window of occurrences (not infinite RRULE expansion).
5. Local billing adapter only — no card payments until a PSP `BillingProvider` is added.
6. Auth rate limit is in-memory per process (not shared across replicas).
7. OAuth calendar sync requires PREMIUM plan + your own Google/Azure client credentials.
