# Test Results

## 2026-11-28 — AbhiOS 1.1 (daily-use completion)

### Backend (`./gradlew test`)

| Suite | Result |
|-------|--------|
| Full Gradle suite incl. `DailyUseIT`, `CommercialIT`, hardening | Pass |

### Frontend

| Check | Result |
|-------|--------|
| `npm run build` | Pass |
| `npm run test:e2e` (3 auth/axe smokes) | Pass |
