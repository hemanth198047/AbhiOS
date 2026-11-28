import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type JournalEntry } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
import { PageHeader } from "../components/PageHeader";

export function JournalPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [entries, setEntries] = useState<JournalEntry[]>([]);
  const [body, setBody] = useState("");
  const [entryType, setEntryType] = useState("DAILY");
  const [editing, setEditing] = useState<JournalEntry | null>(null);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setEntries(await api.listJournal(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load journal"));
  }, [refresh]);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      if (editing) {
        await api.updateJournal(token, activeWorkspaceId, editing.id, {
          body,
          entryType,
          title: editing.title,
          mood: editing.mood,
          excludeFromAi: true,
        });
      } else {
        await api.createJournal(token, activeWorkspaceId, {
          body,
          entryType,
          excludeFromAi: true,
        });
      }
      setBody("");
      setEditing(null);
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
        icon="reflect"
        kicker="REFLECTIONS"
        title="Journal"
        subtitle="Write privately — entries stay excluded from AI processing by default."
      />
      {error && <p className="error">{error}</p>}
      <form className="panel stack" onSubmit={onSubmit}>
        <label className="field">
          <span>Type</span>
          <select value={entryType} onChange={(e) => setEntryType(e.target.value)}>
            {["DAILY", "GRATITUDE", "LEARNING", "DECISION", "LEADERSHIP", "FREEFORM", "REVIEW"].map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
        </label>
        <label className="field">
          <span>{editing ? "Edit entry" : "Reflection"}</span>
          <textarea value={body} onChange={(e) => setBody(e.target.value)} required />
        </label>
        <div className="row">
          <button className="btn" type="submit">
            {editing ? "Save changes" : "Save entry"}
          </button>
          {editing && (
            <button
              className="btn ghost"
              type="button"
              onClick={() => {
                setEditing(null);
                setBody("");
              }}
            >
              Cancel
            </button>
          )}
        </div>
      </form>
      <div className="list">
        {entries.length === 0 && (
          <EmptyState
            icon="reflect"
            title="No reflections yet"
            hint="Capture a daily note above — gratitude, learning, or a freeform thought."
          />
        )}
        {entries.map((entry) => (
          <div className="list-item" key={entry.id}>
            <div>
              <strong>{entry.title || entry.entryType}</strong>
              <p className="muted">{new Date(entry.createdAt).toLocaleString()}</p>
              <p>{entry.body}</p>
            </div>
            <div className="row">
              {entry.excludeFromAi && <span className="pill">AI excluded</span>}
              <button
                className="btn ghost"
                type="button"
                onClick={() => {
                  setEditing(entry);
                  setBody(entry.body);
                  setEntryType(entry.entryType);
                }}
              >
                Edit
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
