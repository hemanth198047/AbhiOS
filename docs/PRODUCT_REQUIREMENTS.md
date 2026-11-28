# Product Requirements (condensed)

Full authority: `MASTER_PRODUCT_PROMPT.md`.

## MVP + daily-use completion

| ID | Requirement | Status |
|----|-------------|--------|
| PR-AUTH | Local register/login | Done |
| PR-WS | Configurable workspaces + switcher + rename/archive | Done |
| PR-ISO | Cross-workspace data isolation | Done |
| PR-INBOX | Universal text capture + triage (task/goal/note/reminder) | Done |
| PR-TASK | Tasks with due/priority/status/project/edit/delete | Done |
| PR-PROJ | Projects as containers with edit/archive | Done |
| PR-TODAY | Today priorities / overdue | Done |
| PR-CAL | Calendar month grid + CRUD | Done |
| PR-SEARCH | Workspace-scoped search with navigation | Done |
| PR-NOTIFY | Attention notifications + automation cues | Done |
| PR-REVIEW | Daily/weekly reviews with saved answers | Done |
| PR-EXPORT | JSON export + account export/delete | Done |
| PR-INDEP | No dependency on other owner apps | Accepted by design |

## Explicit non-goals (now)

- Card payments / Stripe (local billing adapter is enough for self-host)
- Paid AI APIs by default
- Corporate SSO
- Hardcoded Personal/Wissen/Morgan product logic
