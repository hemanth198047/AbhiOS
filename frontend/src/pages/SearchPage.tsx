import { type FormEvent, useState } from "react";
import { api, type Task } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

export function SearchPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [q, setQ] = useState("");
  const [results, setResults] = useState<Task[]>([]);
  const [error, setError] = useState<string | null>(null);

  async function onSearch(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      setResults(await api.search(token, activeWorkspaceId, q));
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Search failed");
    }
  }

  if (!activeWorkspaceId) {
    return <div className="empty">Select a workspace to search.</div>;
  }

  return (
    <div className="stack">
      <div>
        <h1>Search</h1>
        <p className="muted">Keyword search stays inside the active workspace boundary.</p>
      </div>
      <form className="panel row" onSubmit={onSearch}>
        <label className="field" style={{ flex: 1 }}>
          <span>Query</span>
          <input value={q} onChange={(e) => setQ(e.target.value)} required />
        </label>
        <button className="btn" type="submit">
          Search
        </button>
      </form>
      {error && <p className="error">{error}</p>}
      <div className="list">
        {results.map((t) => (
          <div className="list-item" key={t.id}>
            <div>
              <strong>{t.title}</strong>
              <p className="muted">{t.status}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
