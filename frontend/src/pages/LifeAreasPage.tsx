import { type FormEvent, useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../api/client";
import { PageHeader } from "../components/PageHeader";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

const AREAS: { key: string; title: string; blurb: string }[] = [
  { key: "family", title: "Family", blurb: "Household coordination and family priorities." },
  { key: "finance", title: "Finance", blurb: "Personal money habits, bills, and reviews." },
  { key: "health", title: "Health", blurb: "Wellbeing check-ins and recovery practices." },
  { key: "spiritual", title: "Spiritual", blurb: "Reflection, practice, and meaning." },
  { key: "relationship", title: "Relationships", blurb: "People you invest in outside work." },
  { key: "entrepreneurship", title: "Entrepreneurship", blurb: "Side ventures and builder energy." },
];

type LifeItem = {
  id: string;
  title: string;
  notes?: string | null;
  status: string;
  excludeFromAi: boolean;
};

export function LifeAreasPage() {
  const { area: areaParam } = useParams();
  const area = (areaParam ?? "finance").toLowerCase();
  const meta = AREAS.find((a) => a.key === area) ?? AREAS[1];
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [items, setItems] = useState<LifeItem[]>([]);
  const [title, setTitle] = useState("");
  const [notes, setNotes] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [assist, setAssist] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setItems(await api.listLifeItems(token, activeWorkspaceId, area));
  }, [token, activeWorkspaceId, area]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !title.trim()) return;
    try {
      await api.createLifeItem(token, activeWorkspaceId, area, { title, notes: notes || undefined });
      setTitle("");
      setNotes("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  async function markDone(item: LifeItem) {
    if (!activeWorkspaceId) return;
    await api.updateLifeItem(token, activeWorkspaceId, area, item.id, {
      title: item.title,
      notes: item.notes ?? undefined,
      status: "DONE",
      excludeFromAi: item.excludeFromAi,
    });
    await refresh();
  }

  async function askAi() {
    if (!activeWorkspaceId) return;
    try {
      const res = await api.aiAssist(token, activeWorkspaceId, {
        kind: "SUGGEST_NEXT",
        input: `${meta.title}: ${items
          .filter((i) => i.status !== "DONE")
          .map((i) => i.title)
          .slice(0, 5)
          .join("; ")}`,
      });
      setAssist(`${res.output} (${res.provider}/${res.model})`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Assist failed");
    }
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader
        kicker="LIFE · PHASE 7"
        title={meta.title}
        subtitle={meta.blurb}
        actions={
          <button className="btn secondary" type="button" onClick={() => void askAi()}>
            Ask free AI
          </button>
        }
      />

      <nav className="row" aria-label="Life areas">
        {AREAS.map((a) => (
          <Link key={a.key} className={`pill${a.key === area ? " warn" : ""}`} to={`/life/${a.key}`}>
            {a.title}
          </Link>
        ))}
      </nav>

      {error && <p className="error">{error}</p>}
      {assist && (
        <div className="panel">
          <span className="section-kicker">AI ASSIST</span>
          <p style={{ marginTop: 8 }}>{assist}</p>
        </div>
      )}

      <form className="panel stack" onSubmit={onCreate}>
        <h2>Add item</h2>
        <label className="field">
          <span>Title</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <label className="field">
          <span>Notes</span>
          <textarea value={notes} onChange={(e) => setNotes(e.target.value)} />
        </label>
        <button className="btn" type="submit">
          Save
        </button>
      </form>

      <div className="list">
        {items.length === 0 && <div className="empty">No items yet in {meta.title}.</div>}
        {items.map((item) => (
          <div className="list-item" key={item.id}>
            <div>
              <strong>{item.title}</strong>
              {item.notes && <p className="muted">{item.notes}</p>}
            </div>
            <div className="row">
              <span className="pill">{item.status}</span>
              {item.status !== "DONE" && (
                <button className="btn ghost" type="button" onClick={() => void markDone(item)}>
                  Done
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
