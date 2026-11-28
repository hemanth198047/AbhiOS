# Test Results

## 2026-11-28 (Asia/Kolkata)

### Backend (`./mvnw clean test`)

| Suite | Result |
|-------|--------|
| `AbhiosBackendApplicationTests` | Pass (1) |
| `WorkspaceIsolationIT` | Pass (2) — foreign workspace forbidden; inbox classification |

### Frontend

| Check | Result |
|-------|--------|
| `npm run build` | Pass |

### Live smoke (localhost)

| Step | Result |
|------|--------|
| Register | Pass |
| Create two workspaces | Pass |
| Create tasks per workspace | Pass |
| Inbox capture + URGENT/Friday heuristics | Pass |
| Today dueToday for scoped workspace | Pass |
| `/actuator/health` | UP |
| Frontend `:5173` | HTTP 200 |
