import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { api, type TodayResponse } from "../api/client";
import { Icon } from "../components/Icon";
import { PageHeader } from "../components/PageHeader";
import { openPomodoroWindow } from "../lib/pomodoroWindow";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

type Insight = { category: string; title: string; detail: string; confidence: number };

function dateKicker() {
  return new Date().toLocaleDateString(undefined, {
    weekday: "long",
    month: "long",
    day: "numeric",
  }).toUpperCase();
}

export function TodayPage() {
  const token = useAuth((s) => s.token)!;
  const displayName = useAuth((s) => s.displayName);
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [data, setData] = useState<TodayResponse | null>(null);
  const [insights, setInsights] = useState<Insight[]>([]);
  const [aiMeta, setAiMeta] = useState<string | null>(null);
  const [assistOut, setAssistOut] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const res = await api.today(token, activeWorkspaceId ? [activeWorkspaceId] : undefined);
        if (!cancelled) setData(res);
        if (activeWorkspaceId) {
          const ai = await api.aiInsights(token, activeWorkspaceId);
          if (!cancelled) {
            setInsights(ai.insights ?? []);
            setAiMeta(
              `${ai.provider}${ai.model ? "/" + ai.model : ""}${ai.selectionReason ? " · " + ai.selectionReason : ""}`,
            );
          }
        }
      } catch (err) {
        if (!cancelled) setError(err instanceof Error ? err.message : "Failed to load today");
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [token, activeWorkspaceId]);

  const firstName = displayName?.split(/\s+/)[0] ?? "there";
  const hour = new Date().getHours();
  const greeting = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";

  const progress = useMemo(() => {
    if (!data) return { done: 0, total: 0, pct: 0 };
    const total =
      data.topPriorities.length + data.dueToday.length + (data.overdueCommitments?.length ?? 0);
    const pressure = data.overdue.length + (data.overdueCommitments?.length ?? 0);
    const done = Math.max(0, Math.min(total, total - pressure));
    const pct = total === 0 ? 12 : Math.max(12, Math.round((done / total) * 100));
    return { done, total: Math.max(total, 1), pct };
  }, [data]);

  async function refreshToday() {
    const res = await api.today(token, activeWorkspaceId ? [activeWorkspaceId] : undefined);
    setData(res);
  }

  async function completeTask(task: TodayResponse["overdue"][number]) {
    try {
      await api.updateTask(token, task.workspaceId, task.id, {
        title: task.title,
        notes: task.notes,
        status: "DONE",
        priority: task.priority,
        dueAt: task.dueAt,
        projectId: task.projectId,
        recurrence: task.recurrence ?? "NONE",
      });
      await refreshToday();
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not complete task");
    }
  }

  return (
    <div className="stack">
      <PageHeader
        kicker={dateKicker()}
        title={`${greeting}, ${firstName}.`}
        subtitle="Here’s what deserves your attention today."
        actions={
          <>
            <button className="btn secondary" type="button" onClick={() => openPomodoroWindow()}>
              <Icon name="timer" size={17} />
              Pomodoro
            </button>
            <button
              className="btn ghost"
              type="button"
              disabled={!activeWorkspaceId}
              onClick={async () => {
                if (!activeWorkspaceId) return;
                try {
                  const res = await api.aiAssist(token, activeWorkspaceId, {
                    kind: "SUGGEST_NEXT",
                    input: "What deserves focus this morning?",
                  });
                  setAssistOut(res.output);
                } catch (err) {
                  setError(err instanceof Error ? err.message : "AI assist failed");
                }
              }}
            >
              <Icon name="spark" size={17} />
              Ask AI
            </button>
            <Link className="primary-button" to="/inbox">
              <Icon name="plus" size={17} />
              Add new
            </Link>
          </>
        }
      />

      {error && (
        <div className="panel stack">
          <p className="error">{error}</p>
          <p className="muted">
            If you just restarted AbhiOS, sign out and sign in again. Local sessions do not survive a wiped
            database.
          </p>
          <button className="btn secondary" type="button" onClick={() => useAuth.getState().clear()}>
            Sign out
          </button>
        </div>
      )}
      {assistOut && (
        <div className="panel stack">
          <span className="section-kicker">FREE AI ASSIST</span>
          <p>{assistOut}</p>
        </div>
      )}
      {aiMeta && <p className="muted">AI: {aiMeta}</p>}
      {!data && !error && <p className="muted">Loading…</p>}

      {data && (
        <>
          <div className="day-progress">
            <div className="progress-copy">
              <span>
                <Icon name="spark" size={17} />
              </span>
              <div>
                <b>{data.capacity?.overcommitted ? "Protect your focus" : "A gentle start"}</b>
                <small>
                  Inbox {data.openInboxCount} · {data.topPriorities.length} priorities ·{" "}
                  {(data.overdueCommitments ?? []).length} overdue commitments
                </small>
              </div>
            </div>
            <div className="progress-bar">
              <i style={{ width: `${progress.pct}%` }} />
            </div>
            <b className="progress-percent">{progress.pct}%</b>
          </div>

          <div className="dashboard-grid">
            <section className="panel">
              <header className="panel-header">
                <div>
                  <span className="section-kicker">MY DAY</span>
                  <h2>Today’s priorities</h2>
                </div>
              </header>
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
                      <div className="row" style={{ gap: 6 }}>
                        <span className="pill">{Math.round(item.score)}</span>
                        <button className="btn ghost" type="button" onClick={() => void completeTask(item.task)}>
                          Done
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
              <Link className="view-link" to="/tasks" style={{ display: "inline-flex", alignItems: "center", gap: 4, marginTop: 14, color: "var(--green)", fontWeight: 700, fontSize: "var(--text-sm)" }}>
                View tasks <Icon name="chevron" size={16} />
              </Link>
            </section>

            <section className="panel">
              <header className="panel-header">
                <div>
                  <span className="section-kicker">WEEKLY FOCUS</span>
                  <h2>Goals needing attention</h2>
                </div>
              </header>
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
              <Link className="view-link" to="/goals" style={{ display: "inline-flex", alignItems: "center", gap: 4, marginTop: 14, color: "var(--green)", fontWeight: 700, fontSize: "var(--text-sm)" }}>
                View goals <Icon name="chevron" size={16} />
              </Link>
            </section>

            <section className="panel">
              <header className="panel-header">
                <div>
                  <span className="section-kicker">SCHEDULE</span>
                  <h2>Today’s calendar</h2>
                </div>
                <span className={`pill${data.capacity?.overcommitted ? " danger" : ""}`}>
                  {data.capacity?.overcommitted ? "Overcommitted" : "Capacity OK"}
                </span>
              </header>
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

            <section className="reflection-card">
              <div className="reflection-top" style={{ display: "flex", justifyContent: "space-between", color: "#5d5166", fontSize: "var(--text-xs)", fontWeight: 700, letterSpacing: "0.08em" }}>
                <span style={{ display: "flex", alignItems: "center", gap: 8 }}>
                  <Icon name="spark" size={18} />
                  A NOTE FROM YOUR SYSTEM
                </span>
              </div>
              {insights[0] ? (
                <>
                  <blockquote>“{insights[0].title}”</blockquote>
                  <p>{insights[0].detail}</p>
                </>
              ) : (
                <>
                  <blockquote>“Direction matters more than speed.”</blockquote>
                  <p>Local insights appear here when commitments, learning, or capacity need attention.</p>
                </>
              )}
              <div className="botanical" aria-hidden="true">
                <i />
                <i />
                <i />
              </div>
            </section>
          </div>

          <section className="panel">
            <header className="panel-header">
              <div>
                <span className="section-kicker">FOLLOW-THROUGH</span>
                <h2>Overdue & due today</h2>
              </div>
            </header>
            <div className="row" style={{ marginBottom: 12 }}>
              <span className="pill danger">Overdue tasks {data.overdue.length}</span>
              <span className="pill warn">Due today {data.dueToday.length}</span>
              <span className="pill danger">
                Overdue commitments {(data.overdueCommitments ?? []).length}
              </span>
            </div>
            <div className="list">
              {(data.overdueCommitments ?? []).map((c) => (
                <div className="list-item" key={c.id}>
                  <div>
                    <strong>{c.promiseText}</strong>
                    <p className="muted">
                      Commitment · {c.counterparty || "Unspecified"}
                      {c.dueAt ? ` · due ${c.dueAt}` : ""}
                    </p>
                  </div>
                  <span className="pill danger">{c.status}</span>
                </div>
              ))}
              {data.overdue.map((t) => (
                <div className="list-item" key={t.id}>
                  <div>
                    <strong>{t.title}</strong>
                    <p className="muted">Task · {t.priority}</p>
                  </div>
                  <div className="row" style={{ gap: 6 }}>
                    <span className="pill danger">Overdue</span>
                    <button className="btn ghost" type="button" onClick={() => void completeTask(t)}>
                      Done
                    </button>
                  </div>
                </div>
              ))}
              {data.dueToday.map((t) => (
                <div className="list-item" key={t.id}>
                  <div>
                    <strong>{t.title}</strong>
                    <p className="muted">Task · {t.priority}</p>
                  </div>
                  <div className="row" style={{ gap: 6 }}>
                    <span className="pill warn">Today</span>
                    <button className="btn ghost" type="button" onClick={() => void completeTask(t)}>
                      Done
                    </button>
                  </div>
                </div>
              ))}
              {data.overdue.length === 0 &&
                data.dueToday.length === 0 &&
                (data.overdueCommitments ?? []).length === 0 && (
                  <div className="empty">Nothing overdue. Protect that calm.</div>
                )}
            </div>
          </section>
        </>
      )}
    </div>
  );
}
