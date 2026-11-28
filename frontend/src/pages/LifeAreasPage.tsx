import { type FormEvent, useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../api/client";
import { PageHeader } from "../components/PageHeader";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

const AREAS: { key: string; title: string; blurb: string }[] = [
  { key: "family", title: "Family", blurb: "Household coordination and family priorities." },
  { key: "finance", title: "Finance", blurb: "Bills, budgets, and money reviews with amounts." },
  { key: "health", title: "Health", blurb: "Wellbeing metrics, check-ins, and recovery practices." },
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
  category?: string | null;
  amount?: number | null;
  unit?: string | null;
};

export function LifeAreasPage() {
  const { area: areaParam } = useParams();
  const area = (areaParam ?? "finance").toLowerCase();
  const meta = AREAS.find((a) => a.key === area) ?? AREAS[1];
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [items, setItems] = useState<LifeItem[]>([]);
  const [summary, setSummary] = useState<{ openCount: number; doneCount: number; amountSum: number; amountUnit?: string | null } | null>(
    null,
  );
  const [title, setTitle] = useState("");
  const [notes, setNotes] = useState("");
  const [category, setCategory] = useState("");
  const [amount, setAmount] = useState("");
  const [unit, setUnit] = useState(area === "finance" ? "INR" : area === "health" ? "steps" : "");
  const [error, setError] = useState<string | null>(null);
  const [assist, setAssist] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    const [list, sum] = await Promise.all([
      api.listLifeItems(token, activeWorkspaceId, area),
      api.lifeAreaSummary(token, activeWorkspaceId, area),
    ]);
    setItems(list);
    setSummary(sum);
  }, [token, activeWorkspaceId, area]);

  useEffect(() => {
    setUnit(area === "finance" ? "INR" : area === "health" ? "steps" : "");
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load"));
  }, [refresh, area]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !title.trim()) return;
    try {
      await api.createLifeItem(token, activeWorkspaceId, area, {
        title,
        notes: notes || undefined,
        category: category || undefined,
        amount: amount ? Number(amount) : undefined,
        unit: unit || undefined,
      });
      setTitle("");
      setNotes("");
      setCategory("");
      setAmount("");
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
      category: item.category,
      amount: item.amount,
      unit: item.unit,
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

      {summary && (
        <div className="row" style={{ flexWrap: "wrap", gap: 8 }}>
          <span className="pill">Open {summary.openCount}</span>
          <span className="pill">Done {summary.doneCount}</span>
          {(area === "finance" || area === "health") && (
            <span className="pill">
              Total {summary.amountSum}
              {summary.amountUnit ? ` ${summary.amountUnit}` : ""}
            </span>
          )}
        </div>
      )}

      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      {assist && (
        <div className="panel">
          <span className="section-kicker">AI ASSIST</span>
          <p style={{ marginTop: 8 }}>{assist}</p>
        </div>
      )}

      <form className="panel stack" onSubmit={onCreate}>
        <h2>{area === "finance" ? "Log money item" : area === "health" ? "Log health entry" : "Add item"}</h2>
        <label className="field">
          <span>Title</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <label className="field">
          <span>Category</span>
          <input
            value={category}
            onChange={(e) => setCategory(e.target.value)}
            placeholder={area === "finance" ? "bills / savings / income" : area === "health" ? "sleep / steps / mood" : "optional"}
          />
        </label>
        <div className="row" style={{ gap: 12 }}>
          <label className="field" style={{ flex: 1 }}>
            <span>Amount / value</span>
            <input type="number" step="any" value={amount} onChange={(e) => setAmount(e.target.value)} />
          </label>
          <label className="field" style={{ width: 120 }}>
            <span>Unit</span>
            <input value={unit} onChange={(e) => setUnit(e.target.value)} />
          </label>
        </div>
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
              <p className="muted">
                {[item.category, item.amount != null ? `${item.amount}${item.unit ? ` ${item.unit}` : ""}` : null]
                  .filter(Boolean)
                  .join(" · ")}
              </p>
              {item.notes && <p className="muted">{item.notes}</p>}
            </div>
            <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
              <span className="pill">{item.status}</span>
              {item.status !== "DONE" && (
                <button className="btn ghost" type="button" onClick={() => void markDone(item)}>
                  Done
                </button>
              )}
              {item.status === "DONE" && (
                <button
                  className="btn ghost"
                  type="button"
                  onClick={async () => {
                    if (!activeWorkspaceId) return;
                    await api.updateLifeItem(token, activeWorkspaceId, area, item.id, {
                      title: item.title,
                      notes: item.notes ?? undefined,
                      status: "OPEN",
                      excludeFromAi: item.excludeFromAi,
                      category: item.category,
                      amount: item.amount,
                      unit: item.unit,
                    });
                    await refresh();
                  }}
                >
                  Reopen
                </button>
              )}
              <button
                className="btn ghost"
                type="button"
                onClick={async () => {
                  if (!activeWorkspaceId) return;
                  if (!window.confirm(`Delete “${item.title}”?`)) return;
                  await api.deleteLifeItem(token, activeWorkspaceId, area, item.id);
                  await refresh();
                }}
              >
                Delete
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
