import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Project } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
import { PageHeader } from "../components/PageHeader";

export function ProjectsPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [projects, setProjects] = useState<Project[]>([]);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [editing, setEditing] = useState<Project | null>(null);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setProjects(await api.listProjects(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load projects"));
  }, [refresh]);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !name.trim()) return;
    try {
      if (editing) {
        await api.updateProject(token, activeWorkspaceId, editing.id, {
          name: name.trim(),
          description: description.trim() || null,
          status: editing.status,
        });
      } else {
        await api.createProject(token, activeWorkspaceId, {
          name: name.trim(),
          description: description.trim() || undefined,
        });
      }
      setName("");
      setDescription("");
      setEditing(null);
      await refresh();
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Save failed");
    }
  }

  async function setStatus(project: Project, status: string) {
    if (!activeWorkspaceId) return;
    await api.updateProject(token, activeWorkspaceId, project.id, {
      name: project.name,
      description: project.description,
      status,
    });
    await refresh();
  }

  if (!activeWorkspaceId) {
    return <div className="empty">Create a workspace first.</div>;
  }

  return (
    <div className="stack">
      <PageHeader
        icon="projects"
        kicker="PROJECTS"
        title="Projects"
        subtitle="Group related work here — then assign tasks from the Tasks page."
      />
      <form className="panel stack" onSubmit={onSubmit}>
        <label className="field">
          <span>{editing ? "Edit project" : "Project name"}</span>
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <label className="field">
          <span>Description</span>
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} rows={2} />
        </label>
        <div className="row">
          <button className="btn" type="submit">
            {editing ? "Save" : "Create"}
          </button>
          {editing && (
            <button
              className="btn ghost"
              type="button"
              onClick={() => {
                setEditing(null);
                setName("");
                setDescription("");
              }}
            >
              Cancel
            </button>
          )}
        </div>
      </form>
      {error && <p className="error">{error}</p>}
      <div className="list">
        {projects.length === 0 && (
          <EmptyState
            icon="projects"
            title="No projects yet"
            hint="Create a project above, then attach tasks so work stays grouped."
          />
        )}
        {projects.map((p) => (
          <div className="list-item" key={p.id}>
            <div>
              <strong>{p.name}</strong>
              <p className="muted">{p.status}</p>
              {p.description && <p className="muted">{p.description}</p>}
            </div>
            <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
              <button
                className="btn ghost"
                type="button"
                onClick={() => {
                  setEditing(p);
                  setName(p.name);
                  setDescription(p.description ?? "");
                }}
              >
                Edit
              </button>
              {p.status !== "ARCHIVED" && (
                <button className="btn ghost" type="button" onClick={() => setStatus(p, "ARCHIVED")}>
                  Archive
                </button>
              )}
              {p.status === "ARCHIVED" && (
                <button className="btn ghost" type="button" onClick={() => setStatus(p, "ACTIVE")}>
                  Restore
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
