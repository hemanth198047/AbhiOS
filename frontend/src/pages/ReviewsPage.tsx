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

  return (
    <div className="stack">
      <PageHeader kicker="REVIEWS" title="Reviews" subtitle="Guided daily and weekly reflection from your actual records." />
      {error && <p className="error">{error}</p>}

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
          </>
        )}
      </section>
    </div>
  );
}
