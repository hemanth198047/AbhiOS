import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { api, type TodayResponse } from "../api/client";
import { EmptyState } from "../components/EmptyState";
import { Icon } from "../components/Icon";
import { PageHeader } from "../components/PageHeader";
import { QuickStart } from "../components/QuickStart";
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
        icon="sun"
        kicker={dateKicker()}
        title={`${greeting}, ${firstName}.`}
        subtitle="Start with one next action — capture, plan, or finish what’s overdue."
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
              Capture
            </Link>
          </>
        }
      />

      <QuickStart />

      {error && (
        <div className="panel stack tone-danger">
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
        <div className="panel stack tone-mint">
          <span className="section-kicker">FREE AI ASSIST</span>
          <p>{assistOut}</p>
        </div>
      )}
      {aiMeta && <p className="muted">AI: {aiMeta}</p>}
      {!data && !error && <p className="muted">Loading your day…</p>}

      {data && (
        <>
          <div className={`day-progress${data.capacity?.overcommitted ? " is-hot" : ""}`}>
            <div className="progress-copy">
              <span className="progress-glyph">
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
            <div className="progress-bar" aria-hidden="true">
              <i style={{ width: `${progress.pct}%` }} />
            </div>
            <b className="progress-percent">{progress.pct}%</b>
          </div>

          <div className="dashboard-grid">
            <section className="panel panel-accent">
              <header className="panel-header">
                <div>
                  <span className="section-kicker">MY DAY</span>
                  <h2>Today’s priorities</h2>
                </div>
              </header>
              {data.topPriorities.length === 0 ? (
                <EmptyState
                  icon="tasks"
                  title="Nothing scored yet"
                  hint="Add a task with a due date — AbhiOS ranks what deserves attention."
                  actionLabel="Add a task"
                  actionTo="/tasks"
                />
              ) : (
                <div className="list">
                  {data.topPriorities.map((item, idx) => (
                    <div className="list-item" key={item.task.id}>
                      <div className="list-item-main">
                        <span className="rank-chip" aria-hidden="true">
                          {idx + 1}
                        </span>
                        <div>
                          <strong>{item.task.title}</strong>
                          <p className="muted">{item.reasons.slice(0, 2).join(" · ")}</p>
                        </div>
                      </div>
                      <div className="row" style={{ gap: 6 }}>
                        <span className="pill">{Math.round(item.score)}</span>
                        <button className="btn" type="button" onClick={() => void completeTask(item.task)}>
                          Done
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
              <Link className="view-link" to="/tasks">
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
                <EmptyState
                  icon="target"
                  title="Goals look supported"
                  hint="Link tasks to goals when you want clearer weekly focus."
                  actionLabel="Open goals"
                  actionTo="/goals"
                />
              ) : (
                <div className="list">
                  {data.goalsNeedingAttention.map((item) => (
                    <Link className="list-item list-item-link" key={item.goal.id} to="/goals">
                      <div>
                        <strong>{item.goal.title}</strong>
                        <p className="muted">{item.reason}</p>
                      </div>
                      <Icon name="chevron" size={16} />
                    </Link>
                  ))}
                </div>
              )}
              <Link className="view-link" to="/goals">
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
                <EmptyState
                  icon="calendar"
                  title="No blocks today"
                  hint="Add a focus or meeting block so the day has a shape."
                  actionLabel="Open calendar"
                  actionTo="/calendar"
                />
              ) : (
                <div className="list">
                  {data.todaysEvents.map((ev) => (
                    <div className="list-item" key={ev.id}>
                      <div className="list-item-main">
                        <span className={`event-dot type-${ev.eventType.toLowerCase()}`} aria-hidden="true" />
                        <div>
                          <strong>{ev.title}</strong>
                          <p className="muted">
                            {ev.eventType} · {new Date(ev.startsAt).toLocaleTimeString()} –{" "}
                            {new Date(ev.endsAt).toLocaleTimeString()}
                          </p>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </section>

            <section className="reflection-card">
              <div className="reflection-top">
                <span>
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
            <div className="stat-row">
              <span className="pill danger">Overdue {data.overdue.length}</span>
              <span className="pill warn">Due today {data.dueToday.length}</span>
              <span className="pill danger">Commitments {(data.overdueCommitments ?? []).length}</span>
            </div>
            <div className="list">
              {(data.overdueCommitments ?? []).map((c) => (
                <Link className="list-item list-item-link" key={c.id} to="/pro">
                  <div>
                    <strong>{c.promiseText}</strong>
                    <p className="muted">
                      Commitment · {c.counterparty || "Unspecified"}
                      {c.dueAt ? ` · due ${c.dueAt}` : ""}
                    </p>
                  </div>
                  <span className="pill danger">{c.status}</span>
                </Link>
              ))}
              {data.overdue.map((t) => (
                <div className="list-item" key={t.id}>
                  <div>
                    <strong>{t.title}</strong>
                    <p className="muted">Task · {t.priority}</p>
                  </div>
                  <div className="row" style={{ gap: 6 }}>
                    <span className="pill danger">Overdue</span>
                    <button className="btn" type="button" onClick={() => void completeTask(t)}>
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
                    <button className="btn" type="button" onClick={() => void completeTask(t)}>
                      Done
                    </button>
                  </div>
                </div>
              ))}
              {data.overdue.length === 0 &&
                data.dueToday.length === 0 &&
                (data.overdueCommitments ?? []).length === 0 && (
                  <EmptyState
                    icon="check"
                    title="Nothing overdue"
                    hint="Protect that calm — or capture the next commitment before it slips."
                    actionLabel="Capture something"
                    actionTo="/inbox"
                  />
                )}
            </div>
          </section>
        </>
      )}
    </div>
  );
}
