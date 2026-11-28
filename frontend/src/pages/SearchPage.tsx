import { type FormEvent, useState } from "react";
import { api, type SearchHit } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

export function SearchPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [q, setQ] = useState("");
  const [hits, setHits] = useState<SearchHit[]>([]);
  const [error, setError] = useState<string | null>(null);

  async function onSearch(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      const res = await api.search(token, activeWorkspaceId, q);
      setHits(res.hits);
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
        <p className="muted">Tasks, notes, and commitments — inside the active workspace only.</p>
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
        {hits.length === 0 && <div className="empty">No matches yet.</div>}
        {hits.map((h) => (
          <div className="list-item" key={`${h.type}-${h.id}`}>
            <div>
              <strong>{h.title}</strong>
              <p className="muted">{h.type}</p>
              {h.snippet && <p>{h.snippet}</p>}
            </div>
            <span className="pill">{h.type}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
