import { type FormEvent, useCallback, useEffect, useState } from "react";
import {
  api,
  type Goal,
  type KeyResult,
  type LifeDomain,
  type Milestone,
  type Task,
} from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
import { PageHeader } from "../components/PageHeader";

export function GoalsPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [domains, setDomains] = useState<LifeDomain[]>([]);
  const [goals, setGoals] = useState<Goal[]>([]);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [selectedGoalId, setSelectedGoalId] = useState<string | null>(null);
  const [keyResults, setKeyResults] = useState<KeyResult[]>([]);
  const [milestones, setMilestones] = useState<Milestone[]>([]);
  const [title, setTitle] = useState("");
  const [category, setCategory] = useState("CAREER");
  const [lifeDomainId, setLifeDomainId] = useState("");
  const [krTitle, setKrTitle] = useState("");
  const [msTitle, setMsTitle] = useState("");
  const [linkTaskId, setLinkTaskId] = useState("");
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    const [d, g, t] = await Promise.all([
      api.listLifeDomains(token, activeWorkspaceId),
      api.listGoals(token, activeWorkspaceId),
      api.listTasks(token, activeWorkspaceId),
    ]);
    setDomains(d);
    setGoals(g);
    setTasks(t.filter((x) => x.status !== "DONE" && x.status !== "CANCELLED"));
    setSelectedGoalId((current) => current ?? g[0]?.id ?? null);
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load goals"));
  }, [refresh]);

  useEffect(() => {
    if (!activeWorkspaceId || !selectedGoalId) {
      setKeyResults([]);
      setMilestones([]);
      return;
    }
    Promise.all([
      api.listKeyResults(token, activeWorkspaceId, selectedGoalId),
      api.listMilestones(token, activeWorkspaceId, selectedGoalId),
    ])
      .then(([krs, mss]) => {
        setKeyResults(krs);
        setMilestones(mss);
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load goal details"));
  }, [token, activeWorkspaceId, selectedGoalId]);

  async function seedDomains() {
    if (!activeWorkspaceId) return;
    try {
      setDomains(await api.seedLifeDomains(token, activeWorkspaceId));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Seed failed");
    }
  }

  async function onCreateGoal(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      const created = await api.createGoal(token, activeWorkspaceId, {
        title,
        category,
        lifeDomainId: lifeDomainId || null,
        measurementType: "QUALITATIVE",
      });
      setTitle("");
      setSelectedGoalId(created.id);
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create goal failed");
    }
  }

  async function addKr(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !selectedGoalId || !krTitle.trim()) return;
    await api.createKeyResult(token, activeWorkspaceId, selectedGoalId, {
      title: krTitle,
      targetValue: 1,
      currentValue: 0,
    });
    setKrTitle("");
    setKeyResults(await api.listKeyResults(token, activeWorkspaceId, selectedGoalId));
  }

  async function addMs(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !selectedGoalId || !msTitle.trim()) return;
    await api.createMilestone(token, activeWorkspaceId, selectedGoalId, { title: msTitle });
    setMsTitle("");
    setMilestones(await api.listMilestones(token, activeWorkspaceId, selectedGoalId));
  }

  async function linkTask(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId || !selectedGoalId || !linkTaskId) return;
    await api.linkGoalTask(token, activeWorkspaceId, selectedGoalId, linkTaskId);
    await refresh();
  }

  if (!activeWorkspaceId) {
    return <div className="empty">Create a workspace to manage goals.</div>;
  }

  const selected = goals.find((g) => g.id === selectedGoalId) ?? null;

  return (
    <div className="stack">
      <PageHeader
        icon="target"
        kicker="WEEKLY FOCUS"
        title="Goals"
        subtitle="Seed life domains, set an objective, then link daily tasks so progress stays visible."
      />

      {error && <p className="error">{error}</p>}

      <section className="panel stack">
        <div className="row" style={{ justifyContent: "space-between" }}>
          <h2>Life domains</h2>
          <button className="btn secondary" type="button" onClick={seedDomains}>
            Seed defaults
          </button>
        </div>
        {domains.length === 0 ? (
          <EmptyState
            icon="heart"
            title="No life domains yet"
            hint="Seed the defaults to give goals a place in Career, Health, Family, and more."
            actionLabel="Seed defaults"
            onAction={() => void seedDomains()}
          />
        ) : (
          <div className="row">
            {domains.map((d) => (
              <span className="pill" key={d.id}>
                {d.name} · w{d.importanceWeight}
              </span>
            ))}
          </div>
        )}
      </section>

      <form className="panel stack" onSubmit={onCreateGoal}>
        <h2>New goal</h2>
        <label className="field">
          <span>Title</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required maxLength={300} />
        </label>
        <div className="row">
          <label className="field" style={{ flex: 1 }}>
            <span>Category</span>
            <select value={category} onChange={(e) => setCategory(e.target.value)}>
              {["CAREER", "LEADERSHIP", "HEALTH", "FAMILY", "LEARNING", "FINANCIAL", "GENERAL"].map((c) => (
                <option key={c} value={c}>
                  {c}
                </option>
              ))}
            </select>
          </label>
          <label className="field" style={{ flex: 1 }}>
            <span>Life domain</span>
            <select value={lifeDomainId} onChange={(e) => setLifeDomainId(e.target.value)}>
              <option value="">None</option>
              {domains.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.name}
                </option>
              ))}
            </select>
          </label>
        </div>
        <button className="btn" type="submit">
          Create goal
        </button>
      </form>

      <section className="panel stack">
        <h2>Active goals</h2>
        {goals.length === 0 ? (
          <EmptyState
            icon="target"
            title="No goals yet"
            hint="Create a goal above — then link tasks so Today can surface what needs attention."
          />
        ) : (
          <div className="list">
            {goals.map((g) => (
              <button
                key={g.id}
                type="button"
                className="list-item"
                style={{
                  textAlign: "left",
                  cursor: "pointer",
                  borderColor: selectedGoalId === g.id ? "var(--accent)" : undefined,
                }}
                onClick={() => setSelectedGoalId(g.id)}
              >
                <div>
                  <strong>{g.title}</strong>
                  <p className="muted">
                    {g.category} · {g.status} · {g.linkedTaskCount} linked task(s)
                  </p>
                </div>
              </button>
            ))}
          </div>
        )}
      </section>

      {selected && (
        <section className="panel stack">
          <h2>{selected.title}</h2>
          <p className="muted">{selected.statement || "No statement yet."}</p>
          <div className="row" style={{ flexWrap: "wrap", gap: 8 }}>
            <span className="pill">{selected.status}</span>
            {selected.status === "ACTIVE" && (
              <button
                className="btn secondary"
                type="button"
                onClick={async () => {
                  if (!activeWorkspaceId) return;
                  await api.updateGoal(token, activeWorkspaceId, selected.id, {
                    title: selected.title,
                    statement: selected.statement,
                    motivation: selected.motivation,
                    category: selected.category,
                    lifeDomainId: selected.lifeDomainId,
                    status: "COMPLETED",
                    measurementType: selected.measurementType,
                  });
                  await refresh();
                }}
              >
                Mark goal complete
              </button>
            )}
            {selected.status !== "ACTIVE" && (
              <button
                className="btn secondary"
                type="button"
                onClick={async () => {
                  if (!activeWorkspaceId) return;
                  await api.updateGoal(token, activeWorkspaceId, selected.id, {
                    title: selected.title,
                    statement: selected.statement,
                    motivation: selected.motivation,
                    category: selected.category,
                    lifeDomainId: selected.lifeDomainId,
                    status: "ACTIVE",
                    measurementType: selected.measurementType,
                  });
                  await refresh();
                }}
              >
                Reopen goal
              </button>
            )}
          </div>

          <form className="row" onSubmit={addKr}>
            <label className="field" style={{ flex: 1 }}>
              <span>Key result</span>
              <input value={krTitle} onChange={(e) => setKrTitle(e.target.value)} required />
            </label>
            <button className="btn" type="submit">
              Add KR
            </button>
          </form>
          <div className="list">
            {keyResults.map((kr) => (
              <div className="list-item" key={kr.id}>
                <div>
                  <strong>{kr.title}</strong>
                  <p className="muted">
                    {kr.currentValue ?? 0}/{kr.targetValue ?? "—"} {kr.unit ?? ""} · {kr.status}
                  </p>
                </div>
                <div className="row" style={{ gap: 6 }}>
                  <button
                    className="btn ghost"
                    type="button"
                    onClick={async () => {
                      if (!activeWorkspaceId) return;
                      const next = (kr.currentValue ?? 0) + 1;
                      await api.updateKeyResult(token, activeWorkspaceId, kr.id, {
                        title: kr.title,
                        targetValue: kr.targetValue,
                        currentValue: next,
                        unit: kr.unit,
                        status:
                          kr.targetValue != null && next >= kr.targetValue ? "COMPLETED" : kr.status,
                      });
                      setKeyResults(await api.listKeyResults(token, activeWorkspaceId, selected.id));
                    }}
                  >
                    +1
                  </button>
                  {kr.status !== "COMPLETED" && (
                    <button
                      className="btn ghost"
                      type="button"
                      onClick={async () => {
                        if (!activeWorkspaceId) return;
                        await api.updateKeyResult(token, activeWorkspaceId, kr.id, {
                          title: kr.title,
                          targetValue: kr.targetValue,
                          currentValue: kr.targetValue ?? kr.currentValue,
                          unit: kr.unit,
                          status: "COMPLETED",
                        });
                        setKeyResults(await api.listKeyResults(token, activeWorkspaceId, selected.id));
                      }}
                    >
                      Complete
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>

          <form className="row" onSubmit={addMs}>
            <label className="field" style={{ flex: 1 }}>
              <span>Milestone</span>
              <input value={msTitle} onChange={(e) => setMsTitle(e.target.value)} required />
            </label>
            <button className="btn" type="submit">
              Add milestone
            </button>
          </form>
          <div className="list">
            {milestones.map((ms) => (
              <div className="list-item" key={ms.id}>
                <div>
                  <strong>{ms.title}</strong>
                  <p className="muted">{ms.status}</p>
                </div>
                {ms.status !== "COMPLETED" && (
                  <button
                    className="btn ghost"
                    type="button"
                    onClick={async () => {
                      if (!activeWorkspaceId) return;
                      await api.updateMilestone(token, activeWorkspaceId, ms.id, {
                        title: ms.title,
                        dueAt: ms.dueAt,
                        status: "COMPLETED",
                      });
                      setMilestones(await api.listMilestones(token, activeWorkspaceId, selected.id));
                    }}
                  >
                    Complete
                  </button>
                )}
              </div>
            ))}
          </div>

          <form className="row" onSubmit={linkTask}>
            <label className="field" style={{ flex: 1 }}>
              <span>Link existing task</span>
              <select value={linkTaskId} onChange={(e) => setLinkTaskId(e.target.value)} required>
                <option value="">Select task</option>
                {tasks.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.title}
                  </option>
                ))}
              </select>
            </label>
            <button className="btn secondary" type="submit">
              Link task
            </button>
          </form>
        </section>
      )}
    </div>
  );
}
