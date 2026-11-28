import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Project } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function ProjectsPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [projects, setProjects] = useState<Project[]>([]);
  const [name, setName] = useState("");
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setProjects(await api.listProjects(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load projects"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createProject(token, activeWorkspaceId, { name });
      setName("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  if (!activeWorkspaceId) {
    return <div className="empty">Create a workspace first.</div>;
  }

  return (
    <div className="stack">
      <PageHeader kicker="PROJECTS" title="Projects" subtitle="Lightweight containers for related work." />
      <form className="panel row" onSubmit={onCreate}>
        <label className="field" style={{ flex: 1 }}>
          <span>Project name</span>
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <button className="btn" type="submit">
          Create
        </button>
      </form>
      {error && <p className="error">{error}</p>}
      <div className="list">
        {projects.length === 0 && <div className="empty">No projects yet.</div>}
        {projects.map((p) => (
          <div className="list-item" key={p.id}>
            <div>
              <strong>{p.name}</strong>
              <p className="muted">{p.status}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
