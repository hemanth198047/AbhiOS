import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Note } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function NotesPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [notes, setNotes] = useState<Note[]>([]);
  const [title, setTitle] = useState("");
  const [body, setBody] = useState("");
  const [noteType, setNoteType] = useState("FLEETING");
  const [tags, setTags] = useState("");
  const [q, setQ] = useState("");
  const [linkSource, setLinkSource] = useState("");
  const [linkTarget, setLinkTarget] = useState("");
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setNotes(await api.listNotes(token, activeWorkspaceId, q || undefined));
  }, [token, activeWorkspaceId, q]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load notes"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createNote(token, activeWorkspaceId, { title, body, noteType, tags: tags || undefined });
      setTitle("");
      setBody("");
      setTags("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  async function onLink(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !linkSource || !linkTarget) return;
    try {
      await api.linkNotes(token, activeWorkspaceId, linkSource, { targetNoteId: linkTarget, linkLabel: "related" });
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Link failed");
    }
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader kicker="SECOND BRAIN" title="Notes" subtitle="Second-brain notes — workspace-isolated, linkable, searchable." />
      {error && <p className="error">{error}</p>}

      <label className="field">
        <span>Search</span>
        <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Title, body, or tags" />
      </label>

      <form className="panel stack" onSubmit={onCreate}>
        <label className="field">
          <span>Title</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <label className="field">
          <span>Type</span>
          <select value={noteType} onChange={(e) => setNoteType(e.target.value)}>
            {["FLEETING", "LITERATURE", "PERMANENT", "PROJECT", "MEETING", "REFERENCE"].map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
        </label>
        <label className="field">
          <span>Body</span>
          <textarea value={body} onChange={(e) => setBody(e.target.value)} required rows={5} />
        </label>
        <label className="field">
          <span>Tags</span>
          <input value={tags} onChange={(e) => setTags(e.target.value)} placeholder="comma,separated" />
        </label>
        <button className="btn" type="submit">
          Save note
        </button>
      </form>

      <form className="panel row" onSubmit={onLink}>
        <label className="field" style={{ flex: 1 }}>
          <span>From</span>
          <select value={linkSource} onChange={(e) => setLinkSource(e.target.value)}>
            <option value="">Select</option>
            {notes.map((n) => (
              <option key={n.id} value={n.id}>
                {n.title}
              </option>
            ))}
          </select>
        </label>
        <label className="field" style={{ flex: 1 }}>
          <span>To</span>
          <select value={linkTarget} onChange={(e) => setLinkTarget(e.target.value)}>
            <option value="">Select</option>
            {notes.map((n) => (
              <option key={n.id} value={n.id}>
                {n.title}
              </option>
            ))}
          </select>
        </label>
        <button className="btn" type="submit">
          Link
        </button>
      </form>

      <div className="list">
        {notes.length === 0 && <div className="empty">No notes yet.</div>}
        {notes.map((n) => (
          <div className="list-item" key={n.id}>
            <div>
              <strong>
                {n.pinned ? "[pinned] " : ""}
                {n.title}
              </strong>
              <p className="muted">
                {n.noteType}
                {n.tags ? ` · ${n.tags}` : ""} · {n.links.length} links
              </p>
              <p>{n.body.length > 180 ? `${n.body.slice(0, 180)}…` : n.body}</p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
