# License Review

## Product license

AbhiOS: **MIT** (`LICENSE`) — commercially compatible.

## Adopted dependencies (initial)

| Dependency | License | Notes |
|------------|---------|-------|
| Spring Boot 4 / Spring | Apache-2.0 | OK |
| jjwt 0.12.6 | Apache-2.0 | OK |
| H2 | MPL-2.0 / EPL | OK for bundling with notices |
| PostgreSQL JDBC | BSD-2 | OK |
| Flyway Community | Apache-2.0 | OK |
| React, Vite, etc. | MIT | OK |

## Rejected for code reuse (inspiration only)

AGPL: Vikunja, Plane, Monica, Joplin clients — copyleft network obligations may constrain future SaaS.

## Action

Maintain `THIRD_PARTY_NOTICES.md` as dependencies grow. Run license scan before commercial launch.
