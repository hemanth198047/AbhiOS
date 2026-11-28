import { type FormEvent, useEffect, useState } from "react";
import { api } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

const EXAMPLE_COLORS = ["#315e50", "#ef8d77", "#76ae8b", "#6fa3b5"];

export function SettingsPage() {
  const token = useAuth((s) => s.token)!;
  const { workspaces, setWorkspaces, activeWorkspaceId } = useWorkspaceStore();
  const [name, setName] = useState("");
  const [color, setColor] = useState(EXAMPLE_COLORS[0]);
  const [error, setError] = useState<string | null>(null);
  const [exportPreview, setExportPreview] = useState<string | null>(null);
  const [templates, setTemplates] = useState<{ key: string; name: string; description: string }[]>([]);
  const [templateMsg, setTemplateMsg] = useState<string | null>(null);

  useEffect(() => {
    api
      .listWorkspaces(token)
      .then(setWorkspaces)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load workspaces"));
    api
      .listWorkspaceTemplates(token)
      .then(setTemplates)
      .catch(() => undefined);
  }, [token, setWorkspaces]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    try {
      const created = await api.createWorkspace(token, { name, color });
      setWorkspaces([...(await api.listWorkspaces(token))]);
      setName("");
      setError(null);
      void created;
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  async function onExport() {
    if (!activeWorkspaceId) return;
    try {
      const payload = await api.exportWorkspace(token, activeWorkspaceId);
      setExportPreview(JSON.stringify(payload, null, 2));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Export failed");
    }
  }

  return (
    <div className="stack">
      <PageHeader kicker="PREFERENCES" title="Settings" subtitle="Workspaces are configurable labels — examples like Personal or client spaces are yours to name." />

      <form className="panel stack" onSubmit={onCreate}>
        <h2>Create workspace</h2>
        <label className="field">
          <span>Name</span>
          <input value={name} onChange={(e) => setName(e.target.value)} required placeholder="e.g. Personal" />
        </label>
        <label className="field">
          <span>Color</span>
          <select value={color} onChange={(e) => setColor(e.target.value)}>
            {EXAMPLE_COLORS.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
        </label>
        <button className="btn" type="submit">
          Create workspace
        </button>
      </form>

      <section className="panel stack">
        <h2>Professional templates</h2>
        <p className="muted">Apply a configurable profile to the active workspace (idempotent seed).</p>
        <div className="list">
          {templates.map((t) => (
            <div className="list-item" key={t.key}>
              <div>
                <strong>{t.name}</strong>
                <p className="muted">{t.description}</p>
              </div>
              <button
                className="btn ghost"
                type="button"
                disabled={!activeWorkspaceId}
                onClick={async () => {
                  if (!activeWorkspaceId) return;
                  try {
                    await api.applyWorkspaceTemplate(token, activeWorkspaceId, t.key);
                    setTemplateMsg(`Applied ${t.name}`);
                    setError(null);
                  } catch (err) {
                    setError(err instanceof Error ? err.message : "Template apply failed");
                  }
                }}
              >
                Apply
              </button>
            </div>
          ))}
        </div>
        {templateMsg && <p className="muted">{templateMsg}</p>}
      </section>

      <section className="panel stack">
        <h2>Your workspaces</h2>
        <div className="list">
          {workspaces.map((w) => (
            <div className="list-item" key={w.id}>
              <div className="row">
                <span className="workspace-dot" style={{ background: w.color || "#2F6F68" }} />
                <strong>{w.name}</strong>
              </div>
              <span className="muted">{w.slug}</span>
            </div>
          ))}
        </div>
        <button className="btn secondary" type="button" onClick={onExport} disabled={!activeWorkspaceId}>
          Export active workspace (JSON)
        </button>
        {exportPreview && (
          <pre
            style={{
              overflow: "auto",
              maxHeight: "18rem",
              background: "var(--bg)",
              padding: "1rem",
              borderRadius: "var(--radius-sm)",
              border: "1px solid var(--line)",
              fontFamily: "var(--font-mono)",
              fontSize: "0.8rem",
            }}
          >
            {exportPreview}
          </pre>
        )}
      </section>

      {error && <p className="error">{error}</p>}
    </div>
  );
}
