import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import { PageHeader } from "../components/PageHeader";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

type Item = {
  id: string;
  type: string;
  title: string;
  body: string;
  href: string;
};

type Rule = { key: string; title: string; detail: string; href: string };

export function NotificationsPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [items, setItems] = useState<Item[]>([]);
  const [rules, setRules] = useState<Rule[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const ids = activeWorkspaceId ? [activeWorkspaceId] : undefined;
    Promise.all([api.notifications(token, ids), api.automationInsights(token, ids)])
      .then(([n, a]) => {
        setItems(n.items);
        setRules(a.rules);
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load"));
  }, [token, activeWorkspaceId]);

  return (
    <div className="stack">
      <PageHeader
        kicker="ATTENTION"
        title="Notifications"
        subtitle="Overdue work, waiting habits, and gentle automation cues — no spam engine."
      />
      {error && <p className="error">{error}</p>}

      <section className="panel stack">
        <h2>Automation cues</h2>
        {rules.length === 0 ? (
          <p className="muted">No automation nudges right now.</p>
        ) : (
          <div className="list">
            {rules.map((r) => (
              <div className="list-item" key={r.key}>
                <div>
                  <strong>{r.title}</strong>
                  <p className="muted">{r.detail}</p>
                </div>
                <Link className="btn ghost" to={r.href}>
                  Open
                </Link>
              </div>
            ))}
          </div>
        )}
      </section>

      <section className="list">
        {items.length === 0 && <div className="empty">All clear — nothing needs attention.</div>}
        {items.map((item) => (
          <div className="list-item" key={item.id}>
            <div>
              <strong>{item.title}</strong>
              <p className="muted">
                {item.type} · {item.body}
              </p>
            </div>
            <Link className="btn ghost" to={item.href}>
              View
            </Link>
          </div>
        ))}
      </section>
    </div>
  );
}
