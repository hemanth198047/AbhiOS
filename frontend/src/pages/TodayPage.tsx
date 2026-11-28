import { useEffect, useState } from "react";
import { api, type TodayResponse } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

type Insight = { category: string; title: string; detail: string; confidence: number };

export function TodayPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [data, setData] = useState<TodayResponse | null>(null);
  const [insights, setInsights] = useState<Insight[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const res = await api.today(token, activeWorkspaceId ? [activeWorkspaceId] : undefined);
        if (!cancelled) setData(res);
        if (activeWorkspaceId) {
          const ai = await api.aiInsights(token, activeWorkspaceId);
          if (!cancelled) setInsights(ai.insights ?? []);
        }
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
            <span className="pill danger">
              Overdue commitments {(data.overdueCommitments ?? []).length}
            </span>
            <span className="pill">Goals needing attention {data.goalsNeedingAttention.length}</span>
            <span className={`pill${data.capacity?.overcommitted ? " danger" : ""}`}>
              {data.capacity?.overcommitted ? "Overcommitted" : "Capacity OK"}
            </span>
          </div>

          {data.capacity && (
            <section className="panel stack">
              <h2>Capacity</h2>
              <p className="muted">{data.capacity.explanation}</p>
              <p className="muted">
                Scheduled {data.capacity.scheduledMinutes} min · open tasks {data.capacity.openTaskCount}
              </p>
            </section>
          )}

          {insights.length > 0 && (
            <section className="panel stack">
              <h2>Local insights</h2>
              <p className="muted">Deterministic provider — no paid AI.</p>
              <div className="list">
                {insights.map((i) => (
                  <div className="list-item" key={`${i.category}-${i.title}`}>
                    <div>
                      <strong>{i.title}</strong>
                      <p className="muted">{i.category}</p>
                      <p>{i.detail}</p>
                    </div>
                  </div>
                ))}
              </div>
            </section>
          )}

          <section className="panel stack">
            <h2>Today&apos;s schedule</h2>
            {(data.todaysEvents ?? []).length === 0 ? (
              <div className="empty">No calendar blocks today.</div>
            ) : (
              <div className="list">
                {data.todaysEvents.map((ev) => (
                  <div className="list-item" key={ev.id}>
                    <div>
                      <strong>{ev.title}</strong>
                      <p className="muted">
                        {ev.eventType} · {new Date(ev.startsAt).toLocaleTimeString()} –{" "}
                        {new Date(ev.endsAt).toLocaleTimeString()}
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </section>

          <section className="panel stack">
            <h2>Top priorities</h2>
            {data.topPriorities.length === 0 ? (
              <div className="empty">No open tasks to score yet.</div>
            ) : (
              <div className="list">
                {data.topPriorities.map((item) => (
                  <div className="list-item" key={item.task.id}>
                    <div>
                      <strong>{item.task.title}</strong>
                      <p className="muted">{item.reasons.slice(0, 2).join(" · ")}</p>
                    </div>
                    <span className="pill">{Math.round(item.score)}</span>
                  </div>
                ))}
              </div>
            )}
          </section>

          <section className="panel stack">
            <h2>Goals needing attention</h2>
            {data.goalsNeedingAttention.length === 0 ? (
              <div className="empty">Active goals look supported.</div>
            ) : (
              <div className="list">
                {data.goalsNeedingAttention.map((item) => (
                  <div className="list-item" key={item.goal.id}>
                    <div>
                      <strong>{item.goal.title}</strong>
                      <p className="muted">{item.reason}</p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </section>

          <section className="panel stack">
            <h2>Overdue commitments</h2>
            {(data.overdueCommitments ?? []).length === 0 ? (
              <div className="empty">No overdue professional commitments.</div>
            ) : (
              <div className="list">
                {data.overdueCommitments.map((c) => (
                  <div className="list-item" key={c.id}>
                    <div>
                      <strong>{c.promiseText}</strong>
                      <p className="muted">
                        {c.counterparty || "Unspecified"}
                        {c.dueAt ? ` · due ${c.dueAt}` : ""}
                      </p>
                    </div>
                    <span className="pill danger">{c.status}</span>
                  </div>
                ))}
              </div>
            )}
          </section>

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
