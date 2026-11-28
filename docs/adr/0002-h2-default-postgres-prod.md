# ADR 0002 — H2 default, PostgreSQL production

## Status

Accepted

## Context

Docker and PostgreSQL are not always available. Product must start on a clean Windows machine with Java + Node only.

## Decision

- Default Spring profile uses H2 file database under `./data/abhios`.
- Profile `postgres` uses PostgreSQL via env vars.
- Same Flyway migrations written for PostgreSQL-compatible SQL; H2 runs in PostgreSQL compatibility mode where needed.

## Consequences

- Simplest possible onboarding.
- Production/self-host still uses Postgres.
- Some PG-specific features (pgvector) deferred until Postgres is the active store.
