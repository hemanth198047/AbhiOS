import { type FormEvent, useCallback, useEffect, useState } from "react";
import {
  api,
  type PersonalValue,
  type BehavioralReflection,
  type WheelAssessment,
} from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

const DEFAULT_DOMAINS = [
  "Career",
  "Finance",
  "Health",
  "Family",
  "Friends",
  "Growth",
  "Recreation",
  "Environment",
];

export function GrowthPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [values, setValues] = useState<PersonalValue[]>([]);
  const [reflections, setReflections] = useState<BehavioralReflection[]>([]);
  const [wheels, setWheels] = useState<WheelAssessment[]>([]);
  const [domains, setDomains] = useState<string[]>(DEFAULT_DOMAINS);
  const [valueName, setValueName] = useState("");
  const [valueDesc, setValueDesc] = useState("");
  const [situation, setSituation] = useState("");
  const [emotion, setEmotion] = useState("");
  const [lesson, setLesson] = useState("");
  const [scores, setScores] = useState<Record<string, number>>({});
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    const [v, r, w, d] = await Promise.all([
      api.listValues(token, activeWorkspaceId),
      api.listReflections(token, activeWorkspaceId),
      api.listWheel(token, activeWorkspaceId),
      api.wheelDomains(token, activeWorkspaceId),
    ]);
    setValues(v);
    setReflections(r);
    setWheels(w);
    setDomains(d.domains);
    setScores((prev) => {
      const next: Record<string, number> = {};
      d.domains.forEach((name) => {
        next[name] = prev[name] ?? 5;
      });
      return next;
    });
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load growth"));
  }, [refresh]);

  async function onCreateValue(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createValue(token, activeWorkspaceId, { name: valueName, description: valueDesc });
      setValueName("");
      setValueDesc("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create value failed");
    }
  }

  async function onCreateReflection(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createReflection(token, activeWorkspaceId, {
        situation,
        emotion,
        lesson,
        excludeFromAi: true,
      });
      setSituation("");
      setEmotion("");
      setLesson("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create reflection failed");
    }
  }

  async function onCreateWheel(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createWheel(token, activeWorkspaceId, {
        scores: domains.map((domainName) => ({ domainName, score: scores[domainName] ?? 5 })),
      });
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Wheel save failed");
    }
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  const latest = wheels[0];

  return (
    <div className="stack">
      <PageHeader kicker="PERSONAL GROWTH" title="Growth" subtitle="Values, behavioral reflections, and Wheel of Life — private by default." />
      {error && <p className="error">{error}</p>}

      <section className="stack">
        <h2>Personal values</h2>
        <form className="panel stack" onSubmit={onCreateValue}>
          <label className="field">
            <span>Value</span>
            <input value={valueName} onChange={(e) => setValueName(e.target.value)} required />
          </label>
          <label className="field">
            <span>Why it matters</span>
            <textarea value={valueDesc} onChange={(e) => setValueDesc(e.target.value)} />
          </label>
          <button className="btn" type="submit">
            Add value
          </button>
        </form>
        <div className="list">
          {values.length === 0 && <div className="empty">No values yet.</div>}
          {values.map((v) => (
            <div className="list-item" key={v.id}>
              <div>
                <strong>
                  {v.rankOrder}. {v.name}
                </strong>
                {v.description && <p className="muted">{v.description}</p>}
              </div>
              <button
                className="btn ghost"
                type="button"
                onClick={async () => {
                  if (!activeWorkspaceId) return;
                  await api.updateValue(token, activeWorkspaceId, v.id, {
                    name: v.name,
                    description: v.description,
                    rankOrder: Math.max(1, (v.rankOrder ?? 1) - 1),
                  });
                  await refresh();
                }}
              >
                Raise rank
              </button>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Behavioral reflection</h2>
        <form className="panel stack" onSubmit={onCreateReflection}>
          <label className="field">
            <span>Situation</span>
            <textarea value={situation} onChange={(e) => setSituation(e.target.value)} required />
          </label>
          <label className="field">
            <span>Emotion</span>
            <input value={emotion} onChange={(e) => setEmotion(e.target.value)} />
          </label>
          <label className="field">
            <span>Lesson</span>
            <textarea value={lesson} onChange={(e) => setLesson(e.target.value)} />
          </label>
          <button className="btn" type="submit">
            Save reflection
          </button>
        </form>
        <div className="list">
          {reflections.length === 0 && <div className="empty">No reflections yet.</div>}
          {reflections.map((r) => (
            <div className="list-item" key={r.id}>
              <div>
                <strong>{r.situation}</strong>
                <p className="muted">{new Date(r.createdAt).toLocaleString()}</p>
                {r.emotion && <p>Emotion: {r.emotion}</p>}
                {r.lesson && <p>{r.lesson}</p>}
              </div>
              {r.excludeFromAi && <span className="pill">AI excluded</span>}
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Wheel of Life</h2>
        {latest && (
          <div className="panel stack">
            <p>
              Latest ({latest.assessedOn}) · average <strong>{latest.averageScore}</strong>/10
            </p>
            <div className="list">
              {latest.scores.map((s) => (
                <div className="list-item" key={s.id}>
                  <span>{s.domainName}</span>
                  <span className="pill">{s.score}/10</span>
                </div>
              ))}
            </div>
          </div>
        )}
        <form className="panel stack" onSubmit={onCreateWheel}>
          {domains.map((d) => (
            <label className="field" key={d}>
              <span>
                {d}: {scores[d] ?? 5}
              </span>
              <input
                type="range"
                min={1}
                max={10}
                value={scores[d] ?? 5}
                onChange={(e) => setScores((prev) => ({ ...prev, [d]: Number(e.target.value) }))}
              />
            </label>
          ))}
          <button className="btn" type="submit">
            Save assessment
          </button>
        </form>
      </section>
    </div>
  );
}
