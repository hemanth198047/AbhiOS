import { useEffect, useState } from "react";
import { api, type TodayResponse } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

export function TodayPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [data, setData] = useState<TodayResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const res = await api.today(token, activeWorkspaceId ? [activeWorkspaceId] : undefined);
        if (!cancelled) setData(res);
      } catch (err) {
        if (!cancelled) setError(err instanceof Error ? err.message : "Failed to load today");
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [token, activeWorkspaceId]);

  return (
    <div className="stack">
      <div>
        <h1>Today</h1>
        <p className="muted">What deserves attention now — without the noise.</p>
      </div>
      {error && <p className="error">{error}</p>}
      {!data && !error && <p className="muted">Loading…</p>}
      {data && (
        <>
          <div className="row">
            <span className="pill">Inbox {data.openInboxCount}</span>
            <span className="pill warn">Due today {data.dueToday.length}</span>
            <span className="pill danger">Overdue {data.overdue.length}</span>
          </div>

          <section className="panel stack">
            <h2>Overdue</h2>
            {data.overdue.length === 0 ? (
              <div className="empty">Nothing overdue. Protect that calm.</div>
            ) : (
              <div className="list">
                {data.overdue.map((t) => (
                  <div className="list-item" key={t.id}>
                    <div>
                      <strong>{t.title}</strong>
                      <p className="muted">{t.priority}</p>
                    </div>
                    <span className="pill danger">Overdue</span>
                  </div>
                ))}
              </div>
            )}
          </section>

          <section className="panel stack">
            <h2>Due today</h2>
            {data.dueToday.length === 0 ? (
              <div className="empty">No due dates for today in this workspace.</div>
            ) : (
              <div className="list">
                {data.dueToday.map((t) => (
                  <div className="list-item" key={t.id}>
                    <div>
                      <strong>{t.title}</strong>
                      <p className="muted">{t.priority}</p>
                    </div>
                    <span className="pill warn">Today</span>
                  </div>
                ))}
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}
