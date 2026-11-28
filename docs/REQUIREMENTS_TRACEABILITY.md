# Requirements Traceability (Phase 1 slice)

| Requirement | Implementation | Test |
|-------------|----------------|------|
| PR-AUTH | `AuthService`, `AuthController` | Register in `WorkspaceIsolationIT` |
| PR-WS | `WorkspaceService` | Create workspace in IT |
| PR-ISO | `WorkspaceAccessService` | `usersCannotReadTasksFromForeignWorkspaces` |
| PR-INBOX | `InboxService`, `InboxClassifier` | `inboxCaptureSuggestsDeterministicClassification` |
| PR-TASK | `TaskService` | Create via IT |
| PR-PROJ | `ProjectService` | Manual / upcoming |
| PR-TODAY | `TodayService` | Manual / upcoming |
| PR-SEARCH | `TaskRepository.search` | Manual / upcoming |
| PR-EXPORT | `ExportService` | Forbidden path in IT |
| PR-INDEP | Architecture / no foreign product deps | Review |
