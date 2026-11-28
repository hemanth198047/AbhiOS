# Security Model

## Principles

1. Defense in depth — frontend never sole gate.
2. Workspace isolation is a hard boundary.
3. Least privilege for integrations (none yet).
4. Local-first secrets; no paid cloud AI required.

## Authentication

- Local email/password registration and login.
- Passwords hashed with BCrypt.
- Stateless JWT (Bearer) for API access.
- JWT secret from env `ABHIOS_JWT_SECRET` (dev default documented, not for production).
- Per-IP rate limit on `/api/v1/auth/**` (`ABHIOS_AUTH_RATE_LIMIT_*`).

## Authorization

- Authenticated user required for all `/api/v1/**` except `/api/v1/auth/**` and health.
- Workspace operations require membership (`OWNER` or `MEMBER`).
- Cross-workspace queries forbidden unless explicitly allowed unified endpoints with membership intersection.

## Transport / browser hardening (API)

- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Referrer-Policy: no-referrer`
- Restrictive API `Content-Security-Policy`
- Multipart/request body size caps (2MB)

## Data classification (initial)

| Class | Examples | Default handling |
|-------|----------|------------------|
| Personal | Personal workspace tasks | Local DB, user export |
| Private | Journal (future) | Exclude from AI; workspace-locked |
| Internal/Confidential | Pro workspace notes | Same isolation; no external AI by default |

## Threat highlights

| Threat | Mitigation |
|--------|------------|
| IDOR across workspaces | Membership check + repository filters |
| JWT theft | Short expiry; HTTPS in prod; no token in logs |
| Prompt injection (future) | Retrieve only authorized context; treat content as data |
| Dependency risk | License inventory + updates |

See also `docs/THREAT_MODEL.md`.
