import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type InboxItem } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
import { PageHeader } from "../components/PageHeader";

type Action = "CREATE_TASK" | "CREATE_GOAL" | "CREATE_NOTE" | "CREATE_REMINDER" | "TRASH";

export function InboxPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [items, setItems] = useState<InboxItem[]>([]);
  const [text, setText] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const refresh = useCallback(async () => {
    const list = await api.listInbox(token);
    setItems(list);
  }, [token]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load inbox"));
  }, [refresh]);

  async function onCapture(e: FormEvent) {
    e.preventDefault();
    if (!text.trim()) return;
    setBusy(true);
    setError(null);
    try {
      await api.captureInbox(token, { text, workspaceId: activeWorkspaceId });
      setText("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Capture failed");
    } finally {
      setBusy(false);
    }
  }

  async function processItem(item: InboxItem, action: Action) {
    setBusy(true);
    setError(null);
    try {
      await api.processInbox(token, item.id, {
        action,
        workspaceId: item.workspaceId ?? activeWorkspaceId,
        title: item.suggestedTitle ?? undefined,
        priority: item.suggestedPriority ?? undefined,
        dueAt: item.suggestedDueAt ?? undefined,
      });
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Process failed");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="stack">
      <PageHeader
        icon="inbox"
        kicker="CAPTURE"
        title="Inbox"
        subtitle="Park a thought in one step — then turn it into a task, goal, note, or reminder."
      />

      <form className="panel stack tone-mint" onSubmit={onCapture}>
        <label className="field">
          <span>Quick capture</span>
          <textarea
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder='e.g. "Prepare the architecture presentation by Friday — urgent"'
            required
          />
        </label>
        <div className="row">
          <button className="btn" type="submit" disabled={busy}>
            Capture
          </button>
          <span className="muted">Deterministic classification · zero AI cost</span>
        </div>
      </form>

      {error && <p className="error">{error}</p>}

      <section className="stack">
        {items.length === 0 ? (
          <EmptyState
            icon="check"
            title="Inbox zero"
            hint="Capture the next thought when it arrives — AbhiOS will suggest how to clarify it."
          />
        ) : (
          <div className="list">
            {items.map((item) => (
              <div className="list-item" key={item.id}>
                <div className="stack" style={{ gap: "0.35rem" }}>
                  <strong>{item.rawText}</strong>
                  <div className="row">
                    <span className="pill">{item.suggestedType ?? "ITEM"}</span>
                    {item.suggestedPriority && item.suggestedPriority !== "NONE" && (
                      <span className="pill warn">{item.suggestedPriority}</span>
                    )}
                    {item.suggestedDueAt && (
                      <span className="pill">{new Date(item.suggestedDueAt).toLocaleString()}</span>
                    )}
                  </div>
                </div>
                <div className="row" style={{ flexWrap: "wrap", gap: 6 }}>
                  <button className="btn" type="button" disabled={busy} onClick={() => processItem(item, "CREATE_TASK")}>
                    Task
                  </button>
                  <button
                    className="btn secondary"
                    type="button"
                    disabled={busy}
                    onClick={() => processItem(item, "CREATE_GOAL")}
                  >
                    Goal
                  </button>
                  <button
                    className="btn secondary"
                    type="button"
                    disabled={busy}
                    onClick={() => processItem(item, "CREATE_NOTE")}
                  >
                    Note
                  </button>
                  <button
                    className="btn secondary"
                    type="button"
                    disabled={busy}
                    onClick={() => processItem(item, "CREATE_REMINDER")}
                  >
                    Reminder
                  </button>
                  <button
                    className="btn ghost"
                    type="button"
                    disabled={busy}
                    onClick={() => processItem(item, "TRASH")}
                  >
                    Trash
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
