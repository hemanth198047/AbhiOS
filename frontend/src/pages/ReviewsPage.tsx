import { useEffect, useState } from "react";
import { api } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function ReviewsPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [daily, setDaily] = useState<Record<string, unknown> | null>(null);
  const [weekly, setWeekly] = useState<Record<string, unknown> | null>(null);
  const [dailyAnswers, setDailyAnswers] = useState("");
  const [weeklyAnswers, setWeeklyAnswers] = useState("");
  const [msg, setMsg] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const d = await api.dailyReview(token, activeWorkspaceId ? [activeWorkspaceId] : undefined);
        if (!cancelled) setDaily(d);
        if (activeWorkspaceId) {
          const w = await api.weeklyReview(token, activeWorkspaceId);
          if (!cancelled) setWeekly(w);
        }
      } catch (err) {
        if (!cancelled) setError(err instanceof Error ? err.message : "Failed to load reviews");
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [token, activeWorkspaceId]);

  async function save(type: "daily" | "weekly", answers: string) {
    if (!activeWorkspaceId || !answers.trim()) return;
    try {
      await api.saveReview(token, { type, workspaceId: activeWorkspaceId, answers: answers.trim() });
      setMsg(`${type === "daily" ? "Daily" : "Weekly"} review saved to journal`);
      setError(null);
      if (type === "daily") setDailyAnswers("");
      else setWeeklyAnswers("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Save failed");
    }
  }

  return (
    <div className="stack">
      <PageHeader
        icon="reviews"
        kicker="REVIEWS"
        title="Reviews"
        subtitle="Answer a few prompts — save to journal and close the loop for the day or week."
      />
      {error && <p className="error">{error}</p>}
      {msg && <p className="muted">{msg}</p>}

      <section className="panel stack">
        <h2>Daily</h2>
        {!daily ? (
          <p className="muted">Loading…</p>
        ) : (
          <>
            <ol className="muted">
              {((daily.prompts as string[]) ?? []).map((p) => (
                <li key={p}>{p}</li>
              ))}
            </ol>
            <p className="muted">
              Suggested priorities: {((daily.suggestedPriorities as unknown[]) ?? []).length}
            </p>
            <label className="field">
              <span>Your answers</span>
              <textarea
                value={dailyAnswers}
                onChange={(e) => setDailyAnswers(e.target.value)}
                rows={4}
                placeholder="What mattered today? What will you protect tomorrow?"
              />
            </label>
            <button
              className="btn"
              type="button"
              disabled={!activeWorkspaceId || !dailyAnswers.trim()}
              onClick={() => save("daily", dailyAnswers)}
            >
              Save daily review
            </button>
          </>
        )}
      </section>

      <section className="panel stack">
        <h2>Weekly</h2>
        {!activeWorkspaceId ? (
          <div className="empty">Select a workspace.</div>
        ) : !weekly ? (
          <p className="muted">Loading…</p>
        ) : (
          <>
            <ol className="muted">
              {((weekly.prompts as string[]) ?? []).map((p) => (
                <li key={p}>{p}</li>
              ))}
            </ol>
            <p className="muted">
              Active goals summarized: {((weekly.activeGoals as unknown[]) ?? []).length}
            </p>
            <label className="field">
              <span>Your answers</span>
              <textarea
                value={weeklyAnswers}
                onChange={(e) => setWeeklyAnswers(e.target.value)}
                rows={4}
                placeholder="Wins, friction, and one improvement for next week."
              />
            </label>
            <button
              className="btn"
              type="button"
              disabled={!weeklyAnswers.trim()}
              onClick={() => save("weekly", weeklyAnswers)}
            >
              Save weekly review
            </button>
          </>
        )}
      </section>
    </div>
  );
}
