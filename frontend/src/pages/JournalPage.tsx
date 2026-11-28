import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type JournalEntry } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function JournalPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [entries, setEntries] = useState<JournalEntry[]>([]);
  const [body, setBody] = useState("");
  const [entryType, setEntryType] = useState("DAILY");
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setEntries(await api.listJournal(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load journal"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createJournal(token, activeWorkspaceId, {
        body,
        entryType,
        excludeFromAi: true,
      });
      setBody("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader kicker="REFLECTIONS" title="Journal" subtitle="Private by default and excluded from AI processing." />
      {error && <p className="error">{error}</p>}
      <form className="panel stack" onSubmit={onCreate}>
        <label className="field">
          <span>Type</span>
          <select value={entryType} onChange={(e) => setEntryType(e.target.value)}>
            {["DAILY", "GRATITUDE", "LEARNING", "DECISION", "LEADERSHIP", "FREEFORM"].map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
        </label>
        <label className="field">
          <span>Reflection</span>
          <textarea value={body} onChange={(e) => setBody(e.target.value)} required />
        </label>
        <button className="btn" type="submit">
          Save entry
        </button>
      </form>
      <div className="list">
        {entries.length === 0 && <div className="empty">No entries yet.</div>}
        {entries.map((entry) => (
          <div className="list-item" key={entry.id}>
            <div>
              <strong>{entry.entryType}</strong>
              <p className="muted">{new Date(entry.createdAt).toLocaleString()}</p>
              <p>{entry.body}</p>
            </div>
            {entry.excludeFromAi && <span className="pill">AI excluded</span>}
          </div>
        ))}
      </div>
    </div>
  );
}
