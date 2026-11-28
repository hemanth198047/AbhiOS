import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type Flashcard, type LearningRoadmap, type Skill } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function LearningPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [skills, setSkills] = useState<Skill[]>([]);
  const [roadmaps, setRoadmaps] = useState<LearningRoadmap[]>([]);
  const [due, setDue] = useState<Flashcard[]>([]);
  const [skillName, setSkillName] = useState("");
  const [roadmapTitle, setRoadmapTitle] = useState("");
  const [skillId, setSkillId] = useState("");
  const [front, setFront] = useState("");
  const [back, setBack] = useState("");
  const [revealed, setRevealed] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    const [s, r, d] = await Promise.all([
      api.listSkills(token, activeWorkspaceId),
      api.listRoadmaps(token, activeWorkspaceId),
      api.dueFlashcards(token, activeWorkspaceId),
    ]);
    setSkills(s);
    setRoadmaps(r);
    setDue(d);
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load learning"));
  }, [refresh]);

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  const current = due[0];

  return (
    <div className="stack">
      <PageHeader kicker="SKILLS & PRACTICE" title="Learning" subtitle="Skills, roadmaps, and spaced-repetition flashcards." />
      {error && <p className="error">{error}</p>}

      <section className="stack">
        <h2>Skills</h2>
        <form
          className="panel row"
          onSubmit={async (e: FormEvent) => {
            e.preventDefault();
            try {
              await api.createSkill(token, activeWorkspaceId, {
                name: skillName,
                currentLevel: 1,
                targetLevel: 5,
              });
              setSkillName("");
              await refresh();
            } catch (err) {
              setError(err instanceof Error ? err.message : "Skill create failed");
            }
          }}
        >
          <label className="field" style={{ flex: 1 }}>
            <span>Skill</span>
            <input value={skillName} onChange={(e) => setSkillName(e.target.value)} required />
          </label>
          <button className="btn" type="submit">
            Add
          </button>
        </form>
        <div className="list">
          {skills.length === 0 && <div className="empty">No skills yet.</div>}
          {skills.map((s) => (
            <div className="list-item" key={s.id}>
              <div>
                <strong>{s.name}</strong>
                <p className="muted">
                  Level {s.currentLevel} → {s.targetLevel} · {s.status}
                </p>
              </div>
              <div className="row" style={{ gap: 6 }}>
                <button
                  className="btn ghost"
                  type="button"
                  onClick={async () => {
                    const next = Math.min(10, (s.currentLevel ?? 0) + 1);
                    await api.updateSkill(token, activeWorkspaceId, s.id, {
                      name: s.name,
                      category: s.category,
                      description: s.description,
                      currentLevel: next,
                      targetLevel: s.targetLevel,
                      status: next >= (s.targetLevel ?? 10) ? "PROFICIENT" : s.status,
                    });
                    await refresh();
                  }}
                >
                  +1 level
                </button>
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Roadmaps</h2>
        <form
          className="panel stack"
          onSubmit={async (e: FormEvent) => {
            e.preventDefault();
            try {
              const roadmap = await api.createRoadmap(token, activeWorkspaceId, {
                title: roadmapTitle,
                skillId: skillId || undefined,
              });
              await api.addRoadmapMilestone(token, activeWorkspaceId, roadmap.id, {
                title: "First learning checkpoint",
              });
              setRoadmapTitle("");
              await refresh();
            } catch (err) {
              setError(err instanceof Error ? err.message : "Roadmap create failed");
            }
          }}
        >
          <label className="field">
            <span>Title</span>
            <input value={roadmapTitle} onChange={(e) => setRoadmapTitle(e.target.value)} required />
          </label>
          <label className="field">
            <span>Linked skill</span>
            <select value={skillId} onChange={(e) => setSkillId(e.target.value)}>
              <option value="">None</option>
              {skills.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.name}
                </option>
              ))}
            </select>
          </label>
          <button className="btn" type="submit">
            Create roadmap
          </button>
        </form>
        <div className="list">
          {roadmaps.length === 0 && <div className="empty">No roadmaps yet.</div>}
          {roadmaps.map((r) => (
            <div className="list-item" key={r.id}>
              <div>
                <strong>{r.title}</strong>
                <p className="muted">
                  {r.status} · {r.milestones.length} milestones ·{" "}
                  {r.milestones.filter((m) => m.status === "DONE").length} done
                </p>
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Flashcards</h2>
        <form
          className="panel stack"
          onSubmit={async (e: FormEvent) => {
            e.preventDefault();
            try {
              await api.createFlashcard(token, activeWorkspaceId, {
                frontText: front,
                backText: back,
                skillId: skillId || undefined,
              });
              setFront("");
              setBack("");
              setRevealed(null);
              await refresh();
            } catch (err) {
              setError(err instanceof Error ? err.message : "Flashcard create failed");
            }
          }}
        >
          <label className="field">
            <span>Front</span>
            <textarea value={front} onChange={(e) => setFront(e.target.value)} required />
          </label>
          <label className="field">
            <span>Back</span>
            <textarea value={back} onChange={(e) => setBack(e.target.value)} required />
          </label>
          <button className="btn" type="submit">
            Add card
          </button>
        </form>

        <div className="panel stack">
          <h3>Due today ({due.length})</h3>
          {!current && <div className="empty">No cards due. Nice.</div>}
          {current && (
            <>
              <p>
                <strong>{current.frontText}</strong>
              </p>
              {revealed === current.id ? (
                <>
                  <p>{current.backText}</p>
                  <div className="row">
                    {[0, 3, 4, 5].map((q) => (
                      <button
                        key={q}
                        className="btn ghost"
                        type="button"
                        onClick={async () => {
                          await api.reviewFlashcard(token, activeWorkspaceId, current.id, { quality: q });
                          setRevealed(null);
                          await refresh();
                        }}
                      >
                        {q === 0 ? "Again" : q === 3 ? "Hard" : q === 4 ? "Good" : "Easy"}
                      </button>
                    ))}
                  </div>
                </>
              ) : (
                <button className="btn" type="button" onClick={() => setRevealed(current.id)}>
                  Reveal
                </button>
              )}
            </>
          )}
        </div>
      </section>
    </div>
  );
}
