# Phase 9 — Product hardening

AbhiOS hardening focuses on **local single-user reliability** before any commercial multi-tenant work (Phase 10).

## Delivered in 0.9.0

| Area | What shipped |
|------|----------------|
| Security headers | `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy`, API CSP |
| Auth abuse control | Per-IP fixed-window rate limit on `/api/v1/auth/**` (configurable) |
| Request bounds | Multipart / form post capped at 2MB |
| Health / info | Actuator health (incl. DB) + `/actuator/info` product metadata |
| Recovery | `scripts/backup.sh` / `restore.sh` (+ Windows PS1) for H2 `backend/data` |
| Accessibility | Skip link, focus-visible, reduced-motion, auth errors as `role="alert"` |
| UI QA | Playwright + axe smoke on `/auth` (`frontend/e2e`) |
| Tests | `HardeningIT` — health, headers, auth rate limit |

## Operator checklist

1. Set a strong `ABHIOS_JWT_SECRET` for any non-dev machine.
2. Restrict `ABHIOS_CORS_ORIGINS` to your UI origin(s).
3. Run backups before upgrades: `./scripts/backup.sh` (stop first for consistency).
4. Confirm `GET /actuator/health` → `UP` after start.
5. Prefer Postgres (`--postgres`) when more than one process needs the DB.

## Not in Phase 9 (deferred)

- Full WCAG audit automation (axe in CI)
- Edge WAF / distributed rate limiting
- Encryption-at-rest beyond OS/disk controls
- Multi-tenant isolation certification (Phase 10)

See also `docs/SECURITY_MODEL.md`, `docs/THREAT_MODEL.md`, `docs/RELEASE.md`.
