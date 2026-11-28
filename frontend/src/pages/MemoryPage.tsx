import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api } from "../api/client";
import { PageHeader } from "../components/PageHeader";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

type Memory = {
  id: string;
  kind: string;
  content: string;
  sensitivity: string;
  excludeFromAi: boolean;
};

export function MemoryPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [items, setItems] = useState<Memory[]>([]);
  const [kind, setKind] = useState("PREFERENCE");
  const [content, setContent] = useState("");
  const [excludeFromAi, setExcludeFromAi] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setItems(await api.listMemory(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load memory"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !content.trim()) return;
    try {
      await api.createMemory(token, activeWorkspaceId, {
        kind,
        content,
        sensitivity: "PERSONAL",
        excludeFromAi,
      });
      setContent("");
      setExcludeFromAi(false);
      await refresh();
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Save failed");
    }
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader
        kicker="AI · SCOPED MEMORY"
        title="Workspace memory"
        subtitle="Explicit facts AbhiOS may use for assist — only this workspace, only when not excluded."
      />

      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}

      <form className="panel stack" onSubmit={onCreate}>
        <label className="field">
          <span>Kind</span>
          <select value={kind} onChange={(e) => setKind(e.target.value)}>
            <option value="PREFERENCE">Preference</option>
            <option value="HABIT">Work habit</option>
            <option value="GOAL">Goal context</option>
            <option value="DECISION">Past decision</option>
            <option value="FACT">Saved fact</option>
          </select>
        </label>
        <label className="field">
          <span>Content</span>
          <textarea value={content} onChange={(e) => setContent(e.target.value)} required maxLength={4000} />
        </label>
        <label className="row" style={{ alignItems: "center", gap: 10 }}>
          <input type="checkbox" checked={excludeFromAi} onChange={(e) => setExcludeFromAi(e.target.checked)} />
          <span>Exclude from AI retrieval</span>
        </label>
        <button className="btn" type="submit">
          Save memory
        </button>
      </form>

      <div className="list">
        {items.length === 0 && <div className="empty">No memory entries yet.</div>}
        {items.map((m) => (
          <div className="list-item" key={m.id}>
            <div>
              <strong>{m.kind}</strong>
              <p className="muted">{m.content}</p>
              <p className="muted">
                {m.sensitivity}
                {m.excludeFromAi ? " · excluded from AI" : ""}
              </p>
            </div>
            <button
              className="btn ghost"
              type="button"
              onClick={async () => {
                await api.deleteMemory(token, activeWorkspaceId, m.id);
                await refresh();
              }}
            >
              Delete
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
