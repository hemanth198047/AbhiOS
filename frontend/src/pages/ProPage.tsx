import { type FormEvent, useCallback, useEffect, useState } from "react";
import {
  api,
  type Achievement,
  type Commitment,
  type Decision,
  type Meeting,
  type Risk,
  type Stakeholder,
} from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

export function ProPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [stakeholders, setStakeholders] = useState<Stakeholder[]>([]);
  const [commitments, setCommitments] = useState<Commitment[]>([]);
  const [decisions, setDecisions] = useState<Decision[]>([]);
  const [risks, setRisks] = useState<Risk[]>([]);
  const [achievements, setAchievements] = useState<Achievement[]>([]);
  const [meetings, setMeetings] = useState<Meeting[]>([]);
  const [stakeholderName, setStakeholderName] = useState("");
  const [meetingTitle, setMeetingTitle] = useState("");
  const [meetingAgenda, setMeetingAgenda] = useState("");
  const [actionText, setActionText] = useState("");
  const [actionMeetingId, setActionMeetingId] = useState("");
  const [promiseText, setPromiseText] = useState("");
  const [counterparty, setCounterparty] = useState("");
  const [dueAt, setDueAt] = useState("");
  const [stakeholderId, setStakeholderId] = useState("");
  const [decisionTitle, setDecisionTitle] = useState("");
  const [contextText, setContextText] = useState("");
  const [problem, setProblem] = useState("");
  const [rationale, setRationale] = useState("");
  const [riskTitle, setRiskTitle] = useState("");
  const [riskMitigation, setRiskMitigation] = useState("");
  const [achievementTitle, setAchievementTitle] = useState("");
  const [achievementEvidence, setAchievementEvidence] = useState("");
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    const [s, c, d, r, a, m] = await Promise.all([
      api.listStakeholders(token, activeWorkspaceId),
      api.listCommitments(token, activeWorkspaceId),
      api.listDecisions(token, activeWorkspaceId),
      api.listRisks(token, activeWorkspaceId),
      api.listAchievements(token, activeWorkspaceId),
      api.listMeetings(token, activeWorkspaceId),
    ]);
    setStakeholders(s);
    setCommitments(c);
    setDecisions(d);
    setRisks(r);
    setAchievements(a);
    setMeetings(m);
    if (!actionMeetingId && m[0]) setActionMeetingId(m[0].id);
  }, [token, activeWorkspaceId, actionMeetingId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load"));
  }, [refresh]);

  async function onCreateStakeholder(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createStakeholder(token, activeWorkspaceId, { name: stakeholderName });
      setStakeholderName("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Stakeholder create failed");
    }
  }

  async function onCreateCommitment(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createCommitment(token, activeWorkspaceId, {
        promiseText,
        counterparty: counterparty || undefined,
        dueAt: dueAt || undefined,
        stakeholderId: stakeholderId || undefined,
        status: "OPEN",
      });
      setPromiseText("");
      setCounterparty("");
      setDueAt("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Commitment create failed");
    }
  }

  async function markDone(c: Commitment) {
    if (!activeWorkspaceId) return;
    await api.updateCommitment(token, activeWorkspaceId, c.id, {
      promiseText: c.promiseText,
      stakeholderId: c.stakeholderId,
      counterparty: c.counterparty,
      promisedAt: c.promisedAt,
      dueAt: c.dueAt,
      followUpAt: c.followUpAt,
      status: "DONE",
      dependencies: c.dependencies,
      evidence: c.evidence,
      outcome: c.outcome ?? "Completed",
      linkedProjectId: c.linkedProjectId,
      linkedTaskId: c.linkedTaskId,
    });
    await refresh();
  }

  async function onCreateDecision(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createDecision(token, activeWorkspaceId, {
        title: decisionTitle,
        contextText,
        problem,
        rationale,
        status: "PROPOSED",
      });
      setDecisionTitle("");
      setContextText("");
      setProblem("");
      setRationale("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Decision create failed");
    }
  }

  if (!activeWorkspaceId) return <div className="empty">Select a workspace.</div>;

  return (
    <div className="stack">
      <PageHeader kicker="PROFESSIONAL" title="Professional" subtitle="Commitments, stakeholders, and ADR-style decisions for this workspace." />
      {error && <p className="error">{error}</p>}

      <section className="stack">
        <h2>Stakeholders</h2>
        <form className="panel row" onSubmit={onCreateStakeholder}>
          <label className="field" style={{ flex: 1 }}>
            <span>Name</span>
            <input value={stakeholderName} onChange={(e) => setStakeholderName(e.target.value)} required />
          </label>
          <button className="btn" type="submit">
            Add
          </button>
        </form>
        <div className="list">
          {stakeholders.length === 0 && <div className="empty">No stakeholders yet.</div>}
          {stakeholders.map((s) => (
            <div className="list-item" key={s.id}>
              <strong>{s.name}</strong>
              <span className="muted">{s.roleTitle || s.organization || ""}</span>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Commitment register</h2>
        <form className="panel stack" onSubmit={onCreateCommitment}>
          <label className="field">
            <span>Promise</span>
            <textarea value={promiseText} onChange={(e) => setPromiseText(e.target.value)} required />
          </label>
          <div className="row">
            <label className="field" style={{ flex: 1 }}>
              <span>To</span>
              <input value={counterparty} onChange={(e) => setCounterparty(e.target.value)} />
            </label>
            <label className="field">
              <span>Stakeholder</span>
              <select value={stakeholderId} onChange={(e) => setStakeholderId(e.target.value)}>
                <option value="">None</option>
                {stakeholders.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name}
                  </option>
                ))}
              </select>
            </label>
            <label className="field">
              <span>Due</span>
              <input type="date" value={dueAt} onChange={(e) => setDueAt(e.target.value)} />
            </label>
          </div>
          <button className="btn" type="submit">
            Add commitment
          </button>
        </form>
        <div className="list">
          {commitments.length === 0 && <div className="empty">No commitments yet.</div>}
          {commitments.map((c) => (
            <div className="list-item" key={c.id}>
              <div>
                <strong>{c.promiseText}</strong>
                <p className="muted">
                  {c.counterparty || "Unspecified"}
                  {c.dueAt ? ` · due ${c.dueAt}` : ""}
                </p>
              </div>
              <div className="row">
                <span className={`pill${c.overdue ? " warn" : ""}`}>{c.status}</span>
                {c.status !== "DONE" && c.status !== "CANCELLED" && (
                  <button className="btn ghost" type="button" onClick={() => markDone(c)}>
                    Mark done
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Decision journal</h2>
        <form className="panel stack" onSubmit={onCreateDecision}>
          <label className="field">
            <span>Title</span>
            <input value={decisionTitle} onChange={(e) => setDecisionTitle(e.target.value)} required />
          </label>
          <label className="field">
            <span>Context</span>
            <textarea value={contextText} onChange={(e) => setContextText(e.target.value)} />
          </label>
          <label className="field">
            <span>Problem</span>
            <textarea value={problem} onChange={(e) => setProblem(e.target.value)} />
          </label>
          <label className="field">
            <span>Rationale</span>
            <textarea value={rationale} onChange={(e) => setRationale(e.target.value)} />
          </label>
          <button className="btn" type="submit">
            Record decision
          </button>
        </form>
        <div className="list">
          {decisions.length === 0 && <div className="empty">No decisions yet.</div>}
          {decisions.map((d) => (
            <div className="list-item" key={d.id}>
              <div>
                <strong>{d.title}</strong>
                <p className="muted">{d.status}{d.decidedAt ? ` · ${d.decidedAt}` : ""}</p>
                {d.rationale && <p>{d.rationale}</p>}
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Meetings</h2>
        <form
          className="panel stack"
          onSubmit={async (e) => {
            e.preventDefault();
            if (!activeWorkspaceId) return;
            try {
              await api.createMeeting(token, activeWorkspaceId, {
                title: meetingTitle,
                agenda: meetingAgenda,
                participants: counterparty
                  ? [{ displayName: counterparty, roleInMeeting: "Participant" }]
                  : undefined,
              });
              setMeetingTitle("");
              setMeetingAgenda("");
              await refresh();
            } catch (err) {
              setError(err instanceof Error ? err.message : "Meeting create failed");
            }
          }}
        >
          <label className="field">
            <span>Title</span>
            <input value={meetingTitle} onChange={(e) => setMeetingTitle(e.target.value)} required />
          </label>
          <label className="field">
            <span>Agenda</span>
            <textarea value={meetingAgenda} onChange={(e) => setMeetingAgenda(e.target.value)} />
          </label>
          <button className="btn" type="submit">
            Plan meeting
          </button>
        </form>
        <form
          className="panel row"
          onSubmit={async (e) => {
            e.preventDefault();
            if (!activeWorkspaceId || !actionMeetingId) return;
            try {
              await api.addMeetingAction(token, activeWorkspaceId, actionMeetingId, {
                description: actionText,
                promoteToCommitment: true,
              });
              setActionText("");
              await refresh();
            } catch (err) {
              setError(err instanceof Error ? err.message : "Action create failed");
            }
          }}
        >
          <label className="field">
            <span>Meeting</span>
            <select value={actionMeetingId} onChange={(e) => setActionMeetingId(e.target.value)}>
              {meetings.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.title}
                </option>
              ))}
            </select>
          </label>
          <label className="field" style={{ flex: 1 }}>
            <span>Action → commitment</span>
            <input value={actionText} onChange={(e) => setActionText(e.target.value)} required />
          </label>
          <button className="btn" type="submit" disabled={!actionMeetingId}>
            Capture
          </button>
        </form>
        <div className="list">
          {meetings.length === 0 && <div className="empty">No meetings yet.</div>}
          {meetings.map((m) => (
            <div className="list-item" key={m.id}>
              <div>
                <strong>{m.title}</strong>
                <p className="muted">
                  {m.status} · {m.participants.length} participants · {m.actions.length} actions
                </p>
                {m.agenda && <p>{m.agenda}</p>}
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Risks</h2>
        <form
          className="panel stack"
          onSubmit={async (e) => {
            e.preventDefault();
            if (!activeWorkspaceId) return;
            try {
              await api.createRisk(token, activeWorkspaceId, {
                title: riskTitle,
                mitigation: riskMitigation,
                likelihood: "MEDIUM",
                impact: "HIGH",
              });
              setRiskTitle("");
              setRiskMitigation("");
              await refresh();
            } catch (err) {
              setError(err instanceof Error ? err.message : "Risk create failed");
            }
          }}
        >
          <label className="field">
            <span>Risk</span>
            <input value={riskTitle} onChange={(e) => setRiskTitle(e.target.value)} required />
          </label>
          <label className="field">
            <span>Mitigation</span>
            <textarea value={riskMitigation} onChange={(e) => setRiskMitigation(e.target.value)} />
          </label>
          <button className="btn" type="submit">
            Add risk
          </button>
        </form>
        <div className="list">
          {risks.length === 0 && <div className="empty">No risks yet.</div>}
          {risks.map((r) => (
            <div className="list-item" key={r.id}>
              <div>
                <strong>{r.title}</strong>
                <p className="muted">
                  {r.likelihood} × {r.impact} · {r.status}
                </p>
                {r.mitigation && <p>{r.mitigation}</p>}
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="stack">
        <h2>Achievements</h2>
        <form
          className="panel stack"
          onSubmit={async (e) => {
            e.preventDefault();
            if (!activeWorkspaceId) return;
            try {
              await api.createAchievement(token, activeWorkspaceId, {
                title: achievementTitle,
                evidence: achievementEvidence,
              });
              setAchievementTitle("");
              setAchievementEvidence("");
              await refresh();
            } catch (err) {
              setError(err instanceof Error ? err.message : "Achievement create failed");
            }
          }}
        >
          <label className="field">
            <span>Achievement</span>
            <input value={achievementTitle} onChange={(e) => setAchievementTitle(e.target.value)} required />
          </label>
          <label className="field">
            <span>Evidence</span>
            <textarea value={achievementEvidence} onChange={(e) => setAchievementEvidence(e.target.value)} />
          </label>
          <button className="btn" type="submit">
            Record achievement
          </button>
        </form>
        <div className="list">
          {achievements.length === 0 && <div className="empty">No achievements yet.</div>}
          {achievements.map((a) => (
            <div className="list-item" key={a.id}>
              <div>
                <strong>{a.title}</strong>
                <p className="muted">{a.achievedOn}</p>
                {a.evidence && <p>{a.evidence}</p>}
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
