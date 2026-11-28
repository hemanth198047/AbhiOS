import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Note } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
import { PageHeader } from "../components/PageHeader";

export function NotesPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [notes, setNotes] = useState<Note[]>([]);
  const [title, setTitle] = useState("");
  const [body, setBody] = useState("");
  const [noteType, setNoteType] = useState("FLEETING");
  const [tags, setTags] = useState("");
  const [pinned, setPinned] = useState(false);
  const [editing, setEditing] = useState<Note | null>(null);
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

  function resetForm() {
    setTitle("");
    setBody("");
    setTags("");
    setNoteType("FLEETING");
    setPinned(false);
    setEditing(null);
  }

  function startEdit(n: Note) {
    setEditing(n);
    setTitle(n.title);
    setBody(n.body);
    setNoteType(n.noteType);
    setTags(n.tags ?? "");
    setPinned(n.pinned);
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      const payload = {
        title,
        body,
        noteType,
        tags: tags || undefined,
        pinned,
        excludeFromAi: false,
      };
      if (editing) {
        await api.updateNote(token, activeWorkspaceId, editing.id, payload);
      } else {
        await api.createNote(token, activeWorkspaceId, payload);
      }
      resetForm();
      await refresh();
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Save failed");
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

  async function togglePin(n: Note) {
    if (!activeWorkspaceId) return;
    await api.updateNote(token, activeWorkspaceId, n.id, {
      title: n.title,
      body: n.body,
      noteType: n.noteType,
      tags: n.tags,
      pinned: !n.pinned,
      excludeFromAi: n.excludeFromAi,
    });
    await refresh();
  }

  async function remove(n: Note) {
    if (!activeWorkspaceId) return;
    if (!window.confirm(`Delete “${n.title}”?`)) return;
    await api.deleteNote(token, activeWorkspaceId, n.id);
    if (editing?.id === n.id) resetForm();
    await refresh();
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader
        icon="notes"
        kicker="SECOND BRAIN"
        title="Notes"
        subtitle="Capture lasting thoughts — pin, tag, and link notes across this workspace."
      />
      {error && <p className="error">{error}</p>}

      <label className="field">
        <span>Search</span>
        <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Title, body, or tags" />
      </label>

      <form className="panel stack" onSubmit={onSubmit}>
        <label className="field">
          <span>{editing ? "Edit note" : "Title"}</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <div className="row" style={{ flexWrap: "wrap", gap: 12 }}>
          <label className="field" style={{ flex: 1 }}>
            <span>Type</span>
            <select value={noteType} onChange={(e) => setNoteType(e.target.value)}>
              {["FLEETING", "LITERATURE", "PERMANENT", "PROJECT", "MEETING", "REFERENCE"].map((t) => (
                <option key={t} value={t}>
                  {t}
                </option>
              ))}
            </select>
          </label>
          <label className="field" style={{ width: "8rem" }}>
            <span>Pinned</span>
            <select value={pinned ? "yes" : "no"} onChange={(e) => setPinned(e.target.value === "yes")}>
              <option value="no">No</option>
              <option value="yes">Yes</option>
            </select>
          </label>
        </div>
        <label className="field">
          <span>Body</span>
          <textarea value={body} onChange={(e) => setBody(e.target.value)} required rows={5} />
        </label>
        <label className="field">
          <span>Tags</span>
          <input value={tags} onChange={(e) => setTags(e.target.value)} placeholder="comma,separated" />
        </label>
        <div className="row">
          <button className="btn" type="submit">
            {editing ? "Save changes" : "Save note"}
          </button>
          {editing && (
            <button className="btn ghost" type="button" onClick={resetForm}>
              Cancel
            </button>
          )}
        </div>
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
        {notes.length === 0 && (
          <EmptyState
            icon="notes"
            title="No notes yet"
            hint="Write a fleeting or permanent note above — link related ideas when they connect."
          />
        )}
        {notes.map((n) => (
          <div className="list-item" key={n.id}>
            <div>
              <strong>
                {n.pinned ? "★ " : ""}
                {n.title}
              </strong>
              <p className="muted">
                {n.noteType}
                {n.tags ? ` · ${n.tags}` : ""} · {n.links.length} links
              </p>
              <p>{n.body.length > 180 ? `${n.body.slice(0, 180)}…` : n.body}</p>
              {n.links.length > 0 && (
                <p className="muted">
                  Links →{" "}
                  {n.links
                    .map((l) => notes.find((x) => x.id === l.targetNoteId)?.title ?? l.targetNoteId.slice(0, 8))
                    .join(", ")}
                </p>
              )}
            </div>
            <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
              <button className="btn ghost" type="button" onClick={() => startEdit(n)}>
                Edit
              </button>
              <button className="btn ghost" type="button" onClick={() => togglePin(n)}>
                {n.pinned ? "Unpin" : "Pin"}
              </button>
              <button className="btn ghost" type="button" onClick={() => remove(n)}>
                Delete
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
