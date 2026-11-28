import { useEffect } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { api } from "./api/client";
import { AppShell } from "./components/AppShell";
import { AuthPage } from "./pages/AuthPage";
import { CalendarPage } from "./pages/CalendarPage";
import { GoalsPage } from "./pages/GoalsPage";
import { GrowthPage } from "./pages/GrowthPage";
import { HabitsPage } from "./pages/HabitsPage";
import { InboxPage } from "./pages/InboxPage";
import { JournalPage } from "./pages/JournalPage";
import { LearningPage } from "./pages/LearningPage";
import { LifeAreasPage } from "./pages/LifeAreasPage";
import { MemoryPage } from "./pages/MemoryPage";
import { NotesPage } from "./pages/NotesPage";
import { NotificationsPage } from "./pages/NotificationsPage";
import { PomodoroPage } from "./pages/PomodoroPage";
import { ProPage } from "./pages/ProPage";
import { ProjectsPage } from "./pages/ProjectsPage";
import { ReviewsPage } from "./pages/ReviewsPage";
import { SearchPage } from "./pages/SearchPage";
import { SettingsPage } from "./pages/SettingsPage";
import { TasksPage } from "./pages/TasksPage";
import { TodayPage } from "./pages/TodayPage";
import { useAuth } from "./store/auth";
import { useWorkspaceStore } from "./store/workspace";

function Protected() {
  const token = useAuth((s) => s.token);
  const setWorkspaces = useWorkspaceStore((s) => s.setWorkspaces);

  useEffect(() => {
    if (!token) return;
    let cancelled = false;
    (async () => {
      try {
        let list = await api.listWorkspaces(token);
        if (cancelled) return;
        // Older accounts (or wiped DB with a leftover token already cleared) may have none.
        if (list.length === 0) {
          await api.createWorkspace(token, {
            name: "Personal",
            description: "Your default workspace",
            color: "#315e50",
          });
          list = await api.listWorkspaces(token);
        }
        if (!cancelled) setWorkspaces(list);
      } catch {
        // 401 clears session via api client; Navigate below handles redirect.
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [token, setWorkspaces]);

  if (!token) return <Navigate to="/auth" replace />;
  return <AppShell />;
}

export default function App() {
  const token = useAuth((s) => s.token);

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/auth" element={token ? <Navigate to="/" replace /> : <AuthPage />} />
        {/* Standalone companion window — no app shell, so it can sit beside AbhiOS. */}
        <Route path="/pomodoro" element={token ? <PomodoroPage /> : <Navigate to="/auth" replace />} />
        <Route element={<Protected />}>
          <Route index element={<TodayPage />} />
          <Route path="inbox" element={<InboxPage />} />
          <Route path="tasks" element={<TasksPage />} />
          <Route path="projects" element={<ProjectsPage />} />
          <Route path="goals" element={<GoalsPage />} />
          <Route path="calendar" element={<CalendarPage />} />
          <Route path="habits" element={<HabitsPage />} />
          <Route path="journal" element={<JournalPage />} />
          <Route path="growth" element={<GrowthPage />} />
          <Route path="pro" element={<ProPage />} />
          <Route path="notes" element={<NotesPage />} />
          <Route path="learning" element={<LearningPage />} />
          <Route path="life" element={<LifeAreasPage />} />
          <Route path="life/:area" element={<LifeAreasPage />} />
          <Route path="memory" element={<MemoryPage />} />
          <Route path="reviews" element={<ReviewsPage />} />
          <Route path="notifications" element={<NotificationsPage />} />
          <Route path="search" element={<SearchPage />} />
          <Route path="settings" element={<SettingsPage />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
