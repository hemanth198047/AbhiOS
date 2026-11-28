# Development Status

Updated: 2026-11-28 (Asia/Kolkata)

## Phase

Phase 0 complete → Phase 1 vertical slice **smoke-verified locally**

## Completed

- Greenfield inspection
- AGENTS.md, CLAUDE.md, `.cursor/rules/*`
- Architecture, security, research, OSS inventory, ADRs
- Spring Boot 4 backend (auth, workspaces, projects, tasks, inbox, today, search, export)
- React/Vite UI for the same slice
- Workspace isolation API tests
- Windows scripts + docker-compose (Postgres optional)

## In progress / next

- Visual QA / accessibility polish
- Calendar basics
- Backup/restore end-to-end verification on Windows host
- GoalOS foundation (Phase 2)

## Feature status (Phase 1)

| Feature | Status |
|---------|--------|
| Auth | Tested (API) |
| Workspaces + isolation | Tested |
| Inbox capture/classify | Tested |
| Tasks/Projects | Implemented; API covered via isolation flow |
| Today | Implemented |
| Search | Implemented |
| Export JSON | Implemented |
| UI | Implemented; browser QA pending |

## Known issues

- Cloud agent VM has no Docker — Postgres path untested here
- Windows scripts marked for host verification
- Default JWT secret is for local/dev only
