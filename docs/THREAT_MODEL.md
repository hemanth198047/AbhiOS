# Threat Model (initial)

Scope: Phase 0–1 local single-user / single-tenant deployment.

## Assets

- User credentials
- Workspace task/project/inbox data
- Future journals and professional metadata

## Actors

- Legitimate user
- Local attacker with filesystem access
- Network attacker on LAN (if exposed)
- Malicious content imported later

## Top risks (Phase 1)

1. **Broken workspace isolation** — Critical. Mitigated by service-layer membership + tests.
2. **Weak JWT secret in production** — High. Require env override.
3. **H2 file exposure on shared machine** — Medium. OS file permissions; Postgres for shared hosts.
4. **XSS via task titles** — Medium. React escaping; future CSP.
5. **Future AI data leakage** — High (deferred). Design for pre-retrieval filtering.

## Out of scope now

Multi-tenant SaaS isolation verification (Phase 10).
