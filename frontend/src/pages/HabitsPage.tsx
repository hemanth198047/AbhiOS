import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Habit } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function HabitsPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [habits, setHabits] = useState<Habit[]>([]);
  const [title, setTitle] = useState("");
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setHabits(await api.listHabits(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load habits"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createHabit(token, activeWorkspaceId, { title, cadence: "DAILY", targetPerPeriod: 1 });
      setTitle("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  async function complete(habitId: string) {
    if (!activeWorkspaceId) return;
    await api.logHabit(token, activeWorkspaceId, habitId, { completed: true });
    await refresh();
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader kicker="DAILY RHYTHMS" title="Habits" subtitle="Sustainable routines — no punishment for missed days." />
      {error && <p className="error">{error}</p>}
      <form className="panel row" onSubmit={onCreate}>
        <label className="field" style={{ flex: 1 }}>
          <span>New habit</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <button className="btn" type="submit">
          Add
        </button>
      </form>
      <div className="list">
        {habits.length === 0 && <div className="empty">No habits yet.</div>}
        {habits.map((h) => (
          <div className="list-item" key={h.id}>
            <div>
              <strong>{h.title}</strong>
              <p className="muted">
                {h.cadence} · {h.completionsLast7Days}/7 days completed recently
              </p>
            </div>
            {h.active && (
              <button className="btn ghost" type="button" onClick={() => complete(h.id)}>
                Done today
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
