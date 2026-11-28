import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Habit } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
import { PageHeader } from "../components/PageHeader";

export function HabitsPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [habits, setHabits] = useState<Habit[]>([]);
  const [title, setTitle] = useState("");
  const [editing, setEditing] = useState<Habit | null>(null);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setHabits(await api.listHabits(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load habits"));
  }, [refresh]);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !title.trim()) return;
    try {
      if (editing) {
        await api.updateHabit(token, activeWorkspaceId, editing.id, {
          title: title.trim(),
          cadence: editing.cadence,
          targetPerPeriod: editing.targetPerPeriod,
          motivation: editing.motivation,
          active: editing.active,
        });
      } else {
        await api.createHabit(token, activeWorkspaceId, { title: title.trim(), cadence: "DAILY", targetPerPeriod: 1 });
      }
      setTitle("");
      setEditing(null);
      await refresh();
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Save failed");
    }
  }

  async function complete(habitId: string) {
    if (!activeWorkspaceId) return;
    await api.logHabit(token, activeWorkspaceId, habitId, { completed: true });
    await refresh();
  }

  async function toggleActive(habit: Habit) {
    if (!activeWorkspaceId) return;
    await api.updateHabit(token, activeWorkspaceId, habit.id, {
      title: habit.title,
      motivation: habit.motivation,
      cadence: habit.cadence,
      targetPerPeriod: habit.targetPerPeriod,
      active: !habit.active,
    });
    await refresh();
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader
        icon="habit"
        kicker="DAILY RHYTHMS"
        title="Habits"
        subtitle="Name a small routine, mark it done today, and pause anytime — no streaks to punish you."
      />
      {error && <p className="error">{error}</p>}
      <form className="panel row" onSubmit={onSubmit}>
        <label className="field" style={{ flex: 1 }}>
          <span>{editing ? "Rename habit" : "New habit"}</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <button className="btn" type="submit">
          {editing ? "Save" : "Add"}
        </button>
        {editing && (
          <button
            className="btn ghost"
            type="button"
            onClick={() => {
              setEditing(null);
              setTitle("");
            }}
          >
            Cancel
          </button>
        )}
      </form>
      <div className="list">
        {habits.length === 0 && (
          <EmptyState
            icon="habit"
            title="No habits yet"
            hint="Add one small daily rhythm above — consistency beats intensity."
          />
        )}
        {habits.map((h) => (
          <div className="list-item" key={h.id}>
            <div>
              <strong>{h.title}</strong>
              <p className="muted">
                {h.active ? h.cadence : "Paused"} · {h.completionsLast7Days}/7 days completed recently
              </p>
            </div>
            <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
              {h.active && (
                <button className="btn ghost" type="button" onClick={() => complete(h.id)}>
                  Done today
                </button>
              )}
              <button
                className="btn ghost"
                type="button"
                onClick={() => {
                  setEditing(h);
                  setTitle(h.title);
                }}
              >
                Edit
              </button>
              <button className="btn ghost" type="button" onClick={() => toggleActive(h)}>
                {h.active ? "Pause" : "Resume"}
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
