# Test Results

## 2026-11-28 — AbhiOS 1.2

### Backend (`./gradlew test`)

| Suite | Result |
|-------|--------|
| Full Gradle suite incl. `DailyUseIT` (subtasks/recurrence), commercial, hardening | Pass |

### Frontend

| Check | Result |
|-------|--------|
| `npm run build` | Pass |
| `npm run test:e2e` (a11y + authenticated smoke) | Pass |
