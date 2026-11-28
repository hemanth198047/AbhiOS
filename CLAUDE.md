# Claude instructions — AbhiOS

Follow **`AGENTS.md`** as the canonical development guide. Do not duplicate its rules here.

## Session start

1. `git status`
2. Read `AGENTS.md` (if not already loaded)
3. Read `docs/SESSION_HANDOFF.md`
4. Read `docs/DEVELOPMENT_STATUS.md` only if handoff is unclear
5. Continue from the exact next action — do not restart the project

## Claude-specific

- Prefer small, reviewable patches over large rewrites.
- When switching from Cursor: trust the repository state over prior chat.
- Update `docs/SESSION_HANDOFF.md` before ending a session.
- Never claim tests passed without running them.
- Never invent research URLs or license facts.

## Key constraints (reminder)

- Complete product independence from other owner apps
- Strict workspace isolation
- Zero additional paid AI spend by default
- Java/Spring preferred; free & easy-to-deploy first
- MIT-compatible licensing preferred for new dependencies
