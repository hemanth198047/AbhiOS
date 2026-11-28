# Feature Research Matrix

Research date: **2026-11-28**. Sources linked. Assumptions marked.

| Product | Category | Feature | Description | User benefit | Evidence | Potential implementation | Priority | Reuse | Risks |
|---------|----------|---------|-------------|--------------|----------|--------------------------|----------|-------|-------|
| Todoist | Tasks | Natural language quick add | Parse dates/priority from text | Fast capture | Common product docs; Reddit NLP praise | Deterministic parser + optional AI | P0 | None proprietary | Overfitting English |
| Todoist | Tasks | Cross-platform reliability | Tasks sync everywhere | Trust | Market position | Our own sync later | P2 | — | Scope |
| Things 3 | Tasks | Calm Today / Upcoming | Clear daily focus UI | Low cognitive load | Apple App reputation; switcher complaints re Motion | Today dashboard widget | P0 | Inspiration | Don't copy UI |
| Motion | Scheduling | Auto-reschedule | Moves tasks when meetings appear | Less manual planning | Reddit r/productivity; Trustpilot | Deterministic scheduler Phase 2 | P1 | — | Users distrust opaque AI moves |
| Motion | UX | Weak inbox / triage | Hard to capture without full metadata | Friction | Reddit 2024 thread | Strong inbox first | P0 | — | — |
| Sunsama | Planning | Guided daily planning | Intentional day planning | Boundaries | Reviews; pricing complaints | Plan My Day workflow | P1 | — | Paid competitor |
| Super Productivity | OSS tasks | Offline timebox + integrations | Local-first productivity | Privacy | GitHub MIT, ~24k★ | Feature inspiration | P1 | MIT app too large to embed | Electron weight |
| Vikunja | OSS tasks | Lists/Kanban/Gantt self-host | Own your data | Sovereignty | GitHub AGPL | Inspiration only | P2 | AGPL no reuse | License |
| Notion | PKM | Flexible databases | All-in-one | Power users | Market | Avoid becoming Notion clone | P3 | — | Complexity trap |
| Obsidian | PKM | Local markdown links | Knowledge ownership | Portability | Market | KnowledgeOS Phase 5 | P2 | — | — |
| Monica | CRM | Personal CRM follow-ups | Relationship memory | Follow-through | GitHub AGPL | Phase 4 inspiration | P2 | AGPL | License |
| Habitica | Habits | Gamified habits | Motivation | Mixed | Known product | Optional streaks only | P2 | — | Avoid shame mechanics |
| Loop Habit Tracker | Habits | Flexible streaks | Sustainable habits | No punishment | OSS reputation | Phase 3 | P1 | Check license before reuse | — |
| Anki | Learning | Spaced repetition | Retention | Evidence-based | Widely cited | Phase 5 via suitable lib | P2 | License check | — |
| Firefly III | Finance | Self-host finance | Money clarity | Privacy | OSS | Optional Phase 7; don't rebuild accounting | P3 | AGPL likely | Scope |

## Differentiation opportunities (evidence-based)

1. **Life alignment + personality development** in one OS (most tools stop at tasks/calendar).
2. **Hard workspace isolation** for multi-org professionals (rare in consumer planners).
3. **Zero paid AI default** with deterministic planning (Motion/Sunsama cost complaints).
4. **Explainable prioritization** vs opaque auto-schedule (Motion user distrust).

## Limitation

Network research sampled public pages/Reddit/GitHub. Not a full academic survey. Expand matrix as modules are built.
