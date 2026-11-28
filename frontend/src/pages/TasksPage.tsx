import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Task } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function TasksPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [title, setTitle] = useState("");
  const [priority, setPriority] = useState("MEDIUM");
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setTasks(await api.listTasks(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load tasks"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !title.trim()) return;
    try {
      await api.createTask(token, activeWorkspaceId, { title, priority });
      setTitle("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  async function complete(task: Task) {
    if (!activeWorkspaceId) return;
    await api.updateTask(token, activeWorkspaceId, task.id, {
      title: task.title,
      notes: task.notes,
      status: "DONE",
      priority: task.priority,
      dueAt: task.dueAt,
      projectId: task.projectId,
    });
    await refresh();
  }

  if (!activeWorkspaceId) {
    return <div className="empty">Create a workspace in Settings to manage tasks.</div>;
  }

  return (
    <div className="stack">
      <PageHeader kicker="EXECUTION" title="Tasks" subtitle="Scoped to the active workspace only." />

      <form className="panel row" onSubmit={onCreate}>
        <label className="field" style={{ flex: 1 }}>
          <span>New task</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <label className="field" style={{ width: "9rem" }}>
          <span>Priority</span>
          <select value={priority} onChange={(e) => setPriority(e.target.value)}>
            {["NONE", "LOW", "MEDIUM", "HIGH", "URGENT"].map((p) => (
              <option key={p} value={p}>
                {p}
              </option>
            ))}
          </select>
        </label>
        <button className="btn" type="submit">
          Add
        </button>
      </form>

      {error && <p className="error">{error}</p>}

      <div className="list">
        {tasks.length === 0 && <div className="empty">No tasks yet in this workspace.</div>}
        {tasks.map((task) => (
          <div className="list-item" key={task.id}>
            <div>
              <strong>{task.title}</strong>
              <p className="muted">
                {task.status} · {task.priority}
                {task.dueAt ? ` · due ${new Date(task.dueAt).toLocaleString()}` : ""}
              </p>
            </div>
            {task.status !== "DONE" && (
              <button className="btn ghost" type="button" onClick={() => complete(task)}>
                Complete
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
