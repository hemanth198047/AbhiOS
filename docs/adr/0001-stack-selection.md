# ADR 0001 — Stack selection

## Status

Accepted

## Context

Greenfield AbhiOS. Master prompt prefers Java/Spring, React/Vite, PostgreSQL. User preference: Java tech stack where possible; free and easy to deploy.

Environment: Java 21 available; Node 22 available; Docker/Postgres not installed in cloud agent VM.

## Decision

- Backend: Spring Boot 4 modular monolith (Java 21) with **Gradle (Groovy DSL)**
- Frontend: React + TypeScript + Vite
- DB: H2 file mode for zero-deps local; PostgreSQL for production profile
- Auth: JWT + BCrypt
- License strategy: MIT product; prefer MIT/Apache dependencies

## Consequences

- Fast local start without Docker
- Postgres path remains first-class via Flyway + profile
- Spring Boot 4 is newer — watch for API shifts vs Boot 3 docs
- Build/run via `./gradlew` with `build.gradle` / `settings.gradle` (Groovy; Maven removed)
