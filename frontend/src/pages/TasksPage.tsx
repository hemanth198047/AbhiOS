import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Project, type Task } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
import { PageHeader } from "../components/PageHeader";

function toLocalInput(iso?: string | null) {
  if (!iso) return "";
  const d = new Date(iso);
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function TasksPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [projects, setProjects] = useState<Project[]>([]);
  const [title, setTitle] = useState("");
  const [notes, setNotes] = useState("");
  const [priority, setPriority] = useState("MEDIUM");
  const [dueAt, setDueAt] = useState("");
  const [projectId, setProjectId] = useState("");
  const [recurrence, setRecurrence] = useState("NONE");
  const [parentTaskId, setParentTaskId] = useState("");
  const [editing, setEditing] = useState<Task | null>(null);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    const [taskList, projectList] = await Promise.all([
      api.listTasks(token, activeWorkspaceId),
      api.listProjects(token, activeWorkspaceId),
    ]);
    setTasks(taskList);
    setProjects(projectList);
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load tasks"));
  }, [refresh]);

  function resetForm() {
    setTitle("");
    setNotes("");
    setPriority("MEDIUM");
    setDueAt("");
    setProjectId("");
    setRecurrence("NONE");
    setParentTaskId("");
    setEditing(null);
  }

  function startEdit(task: Task) {
    setEditing(task);
    setTitle(task.title);
    setNotes(task.notes ?? "");
    setPriority(task.priority);
    setDueAt(toLocalInput(task.dueAt));
    setProjectId(task.projectId ?? "");
    setRecurrence(task.recurrence ?? "NONE");
    setParentTaskId("");
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !title.trim()) return;
    try {
      const due = dueAt ? new Date(dueAt).toISOString() : null;
      const project = projectId || null;
      if (editing) {
        await api.updateTask(token, activeWorkspaceId, editing.id, {
          title: title.trim(),
          notes: notes.trim() || null,
          priority,
          dueAt: due,
          projectId: project,
          recurrence,
          status: editing.status === "DONE" ? "DONE" : editing.status,
        });
      } else {
        await api.createTask(token, activeWorkspaceId, {
          title: title.trim(),
          notes: notes.trim() || undefined,
          priority,
          dueAt: due,
          projectId: project,
          recurrence,
          parentTaskId: parentTaskId || null,
        });
      }
      resetForm();
      await refresh();
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Save failed");
    }
  }

  async function setStatus(task: Task, status: string) {
    if (!activeWorkspaceId) return;
    await api.updateTask(token, activeWorkspaceId, task.id, {
      title: task.title,
      notes: task.notes,
      status,
      priority: task.priority,
      dueAt: task.dueAt,
      projectId: task.projectId,
      recurrence: task.recurrence ?? "NONE",
    });
    await refresh();
  }

  async function remove(task: Task) {
    if (!activeWorkspaceId) return;
    if (!window.confirm(`Delete “${task.title}”?`)) return;
    await api.deleteTask(token, activeWorkspaceId, task.id);
    if (editing?.id === task.id) resetForm();
    await refresh();
  }

  if (!activeWorkspaceId) {
    return <div className="empty">Create a workspace in Settings to manage tasks.</div>;
  }

  const projectName = (id?: string | null) => projects.find((p) => p.id === id)?.name;

  return (
    <div className="stack">
      <PageHeader
        icon="tasks"
        kicker="EXECUTION"
        title="Tasks"
        subtitle="Add the next action with a due date — complete, reopen, or nest subtasks as you go."
      />

      <form className="panel stack" onSubmit={onSubmit}>
        <div className="row" style={{ flexWrap: "wrap", gap: 12 }}>
          <label className="field" style={{ flex: 2, minWidth: "12rem" }}>
            <span>{editing ? "Edit task" : "New task"}</span>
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
          <label className="field" style={{ width: "12rem" }}>
            <span>Due</span>
            <input type="datetime-local" value={dueAt} onChange={(e) => setDueAt(e.target.value)} />
          </label>
          <label className="field" style={{ width: "11rem" }}>
            <span>Project</span>
            <select value={projectId} onChange={(e) => setProjectId(e.target.value)}>
              <option value="">None</option>
              {projects.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.name}
                </option>
              ))}
            </select>
          </label>
          <label className="field" style={{ width: "9rem" }}>
            <span>Repeat</span>
            <select value={recurrence} onChange={(e) => setRecurrence(e.target.value)}>
              {["NONE", "DAILY", "WEEKLY", "MONTHLY"].map((r) => (
                <option key={r} value={r}>
                  {r}
                </option>
              ))}
            </select>
          </label>
          {!editing && (
            <label className="field" style={{ width: "12rem" }}>
              <span>Subtask of</span>
              <select value={parentTaskId} onChange={(e) => setParentTaskId(e.target.value)}>
                <option value="">Top-level</option>
                {tasks
                  .filter((t) => !t.parentTaskId && t.status !== "DONE" && t.status !== "CANCELLED")
                  .map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.title}
                    </option>
                  ))}
              </select>
            </label>
          )}
        </div>
        <label className="field">
          <span>Notes</span>
          <textarea value={notes} onChange={(e) => setNotes(e.target.value)} rows={2} />
        </label>
        <div className="row">
          <button className="btn" type="submit">
            {editing ? "Save changes" : "Add task"}
          </button>
          {editing && (
            <button className="btn ghost" type="button" onClick={resetForm}>
              Cancel edit
            </button>
          )}
        </div>
      </form>

      {error && <p className="error">{error}</p>}

      <div className="list">
        {tasks.length === 0 && (
          <EmptyState
            icon="tasks"
            title="No tasks yet"
            hint="Create one above with a due date so Today can rank what deserves attention."
          />
        )}
        {tasks.map((task) => (
          <div className="list-item" key={task.id}>
            <div>
              <strong>{task.title}</strong>
              <p className="muted">
                {task.parentTaskId ? "Subtask · " : ""}
                {task.status} · {task.priority}
                {task.recurrence && task.recurrence !== "NONE" ? ` · ${task.recurrence}` : ""}
                {task.dueAt ? ` · due ${new Date(task.dueAt).toLocaleString()}` : ""}
                {projectName(task.projectId) ? ` · ${projectName(task.projectId)}` : ""}
              </p>
              {task.notes && <p className="muted">{task.notes}</p>}
            </div>
            <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
              <button className="btn ghost" type="button" onClick={() => startEdit(task)}>
                Edit
              </button>
              {task.status !== "DONE" && task.status !== "CANCELLED" && (
                <>
                  <button className="btn ghost" type="button" onClick={() => setStatus(task, "IN_PROGRESS")}>
                    Start
                  </button>
                  <button className="btn ghost" type="button" onClick={() => setStatus(task, "DONE")}>
                    Complete
                  </button>
                  <button className="btn ghost" type="button" onClick={() => setStatus(task, "CANCELLED")}>
                    Cancel
                  </button>
                </>
              )}
              <button className="btn ghost" type="button" onClick={() => remove(task)}>
                Delete
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
