import { type FormEvent, useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { api } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

const EXAMPLE_COLORS = ["#315e50", "#ef8d77", "#76ae8b", "#6fa3b5"];

type AiModel = {
  id: string;
  providerId: string;
  displayName: string;
  description: string;
  available: boolean;
  free: boolean;
  availabilityNote: string;
};

type AiSettings = {
  profile: string;
  autoSelect: boolean;
  preferredProvider: string;
  preferredModel: string;
  ollamaBaseUrl: string;
  active: {
    providerId: string;
    modelId: string;
    displayName: string;
    paid: boolean;
    local: boolean;
    reason: string;
  };
};

export function SettingsPage() {
  const token = useAuth((s) => s.token)!;
  const [searchParams, setSearchParams] = useSearchParams();
  const { workspaces, setWorkspaces, activeWorkspaceId } = useWorkspaceStore();
  const [name, setName] = useState("");
  const [color, setColor] = useState(EXAMPLE_COLORS[0]);
  const [renameDrafts, setRenameDrafts] = useState<Record<string, string>>({});
  const [error, setError] = useState<string | null>(null);
  const [exportPreview, setExportPreview] = useState<string | null>(null);
  const [templates, setTemplates] = useState<{ key: string; name: string; description: string }[]>([]);
  const [templateMsg, setTemplateMsg] = useState<string | null>(null);

  const [ai, setAi] = useState<AiSettings | null>(null);
  const [models, setModels] = useState<AiModel[]>([]);
  const [ollamaReachable, setOllamaReachable] = useState(false);
  const [aiBusy, setAiBusy] = useState(false);
  const [aiMsg, setAiMsg] = useState<string | null>(null);

  type Integration = {
    key: string;
    displayName: string;
    description: string;
    optional: boolean;
    localOnly: boolean;
    enabled: boolean;
  };
  const [integrations, setIntegrations] = useState<Integration[]>([]);
  const [icsMsg, setIcsMsg] = useState<string | null>(null);
  const [icsBusy, setIcsBusy] = useState(false);
  const [feedUrl, setFeedUrl] = useState("");
  const [plan, setPlan] = useState<string>("FREE");
  const [planFeatures, setPlanFeatures] = useState<string[]>([]);
  const [inviteEmail, setInviteEmail] = useState("");
  const [inviteToken, setInviteToken] = useState("");
  const [inviteMsg, setInviteMsg] = useState<string | null>(null);
  const [orgName, setOrgName] = useState("");
  const clear = useAuth((s) => s.clear);

  useEffect(() => {
    api
      .listWorkspaces(token)
      .then(setWorkspaces)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load workspaces"));
    api
      .listWorkspaceTemplates(token)
      .then(setTemplates)
      .catch(() => undefined);
    api
      .subscription(token)
      .then((s) => {
        setPlan(s.plan);
        setPlanFeatures(s.features);
      })
      .catch(() => undefined);
    void loadAi();
  }, [token, setWorkspaces]);

  useEffect(() => {
    if (!activeWorkspaceId) {
      setIntegrations([]);
      return;
    }
    api
      .listIntegrations(token, activeWorkspaceId)
      .then(setIntegrations)
      .catch((err) => setError(err instanceof Error ? err.message : "Failed to load integrations"));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    const oauth = searchParams.get("oauth");
    const status = searchParams.get("status");
    if (!oauth && !status) return;
    if (status === "connected") {
      setIcsMsg(`${oauth ?? "Calendar"} connected. Use Sync to pull events (PREMIUM + credentials required).`);
    } else if (status) {
      setIcsMsg(`OAuth status: ${status}`);
    }
    const next = new URLSearchParams(searchParams);
    next.delete("oauth");
    next.delete("status");
    setSearchParams(next, { replace: true });
  }, [searchParams, setSearchParams]);

  async function loadAi() {
    try {
      const [settings, catalog] = await Promise.all([api.aiSettings(token), api.aiModels(token)]);
      setAi(settings);
      setModels(catalog.models);
      setOllamaReachable(catalog.ollamaReachable);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load AI settings");
    }
  }

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    try {
      await api.createWorkspace(token, { name, color });
      setWorkspaces([...(await api.listWorkspaces(token))]);
      setName("");
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  async function onExport() {
    if (!activeWorkspaceId) return;
    try {
      const payload = await api.exportWorkspace(token, activeWorkspaceId);
      setExportPreview(JSON.stringify(payload, null, 2));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Export failed");
    }
  }

  async function saveAi(e: FormEvent) {
    e.preventDefault();
    if (!ai) return;
    setAiBusy(true);
    setAiMsg(null);
    try {
      const saved = await api.updateAiSettings(token, {
        profile: ai.profile,
        autoSelect: ai.autoSelect,
        preferredProvider: ai.preferredProvider,
        preferredModel: ai.preferredModel,
        ollamaBaseUrl: ai.ollamaBaseUrl,
      });
      setAi(saved);
      const catalog = await api.aiModels(token);
      setModels(catalog.models);
      setOllamaReachable(catalog.ollamaReachable);
      setAiMsg(`Active model: ${saved.active.displayName} — ${saved.active.reason}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save AI settings");
    } finally {
      setAiBusy(false);
    }
  }

  async function refreshModels() {
    setAiBusy(true);
    try {
      const catalog = await api.refreshAiModels(token);
      setModels(catalog.models);
      setOllamaReachable(catalog.ollamaReachable);
      const settings = await api.aiSettings(token);
      setAi(settings);
      setAiMsg(`Refreshed. Active: ${catalog.active.displayName} (${catalog.active.reason})`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Refresh failed");
    } finally {
      setAiBusy(false);
    }
  }

  function selectModel(model: AiModel) {
    if (!ai) return;
    setAi({
      ...ai,
      preferredProvider: model.providerId,
      preferredModel: model.id,
      autoSelect: ai.autoSelect,
    });
  }

  return (
    <div className="stack">
      <PageHeader
        icon="settings"
        kicker="PREFERENCES"
        title="Settings"
        subtitle="Workspaces, free AI models, integrations, and export — paid AI stays off unless you add it later."
      />

      <section className="panel stack">
        <div className="panel-header">
          <div>
            <span className="section-kicker">ARTIFICIAL INTELLIGENCE</span>
            <h2>Free models across AbhiOS</h2>
          </div>
          <button className="btn ghost" type="button" disabled={aiBusy} onClick={() => void refreshModels()}>
            Refresh availability
          </button>
        </div>
        <p className="muted">
          Default is zero-cost. Auto-select picks the first available free model (Ollama if running, otherwise
          deterministic local). Paid providers are not offered here.
        </p>

        {ai && (
          <form className="stack" onSubmit={saveAi}>
            <div className="row">
              <span className={`pill${ai.active.paid ? " danger" : ""}`}>
                Active: {ai.active.displayName}
              </span>
              <span className="pill">{ollamaReachable ? "Ollama reachable" : "Ollama offline"}</span>
              <span className="muted">{ai.active.reason}</span>
            </div>

            <label className="field">
              <span>Operating profile</span>
              <select
                value={ai.profile}
                onChange={(e) => setAi({ ...ai, profile: e.target.value })}
              >
                <option value="OFFLINE">Offline — deterministic only</option>
                <option value="ZERO_COST">Zero-cost — free local models (default)</option>
                <option value="BALANCED">Balanced — prefer small free local LLMs</option>
                <option value="QUALITY">Quality — still free/local only in AbhiOS</option>
              </select>
            </label>

            <label className="row" style={{ alignItems: "center", gap: 10 }}>
              <input
                type="checkbox"
                checked={ai.autoSelect}
                onChange={(e) => setAi({ ...ai, autoSelect: e.target.checked })}
              />
              <span>Auto-select best available free model</span>
            </label>

            <label className="field">
              <span>Ollama base URL</span>
              <input
                value={ai.ollamaBaseUrl}
                onChange={(e) => setAi({ ...ai, ollamaBaseUrl: e.target.value })}
                placeholder="http://127.0.0.1:11434"
              />
            </label>

            <div className="list">
              {models.map((m) => (
                <button
                  key={`${m.providerId}:${m.id}`}
                  type="button"
                  className="list-item"
                  style={{
                    width: "100%",
                    textAlign: "left",
                    cursor: "pointer",
                    background:
                      ai.preferredModel === m.id && ai.preferredProvider === m.providerId
                        ? "var(--accent-soft)"
                        : "transparent",
                  }}
                  onClick={() => selectModel(m)}
                >
                  <div>
                    <strong>
                      {m.displayName} {m.free ? "" : "(paid)"}
                    </strong>
                    <p className="muted">{m.description}</p>
                    <p className="muted">{m.availabilityNote}</p>
                  </div>
                  <span className={`pill${m.available ? "" : " warn"}`}>
                    {m.available ? "Available" : "Unavailable"}
                  </span>
                </button>
              ))}
            </div>

            <button className="btn" type="submit" disabled={aiBusy}>
              {aiBusy ? "Saving…" : "Save AI settings"}
            </button>
            {aiMsg && <p className="muted">{aiMsg}</p>}
          </form>
        )}
      </section>

      <form className="panel stack" onSubmit={onCreate}>
        <h2>Create workspace</h2>
        <label className="field">
          <span>Name</span>
          <input value={name} onChange={(e) => setName(e.target.value)} required placeholder="e.g. Personal" />
        </label>
        <label className="field">
          <span>Color</span>
          <select value={color} onChange={(e) => setColor(e.target.value)}>
            {EXAMPLE_COLORS.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
        </label>
        <button className="btn" type="submit">
          Create workspace
        </button>
      </form>

      <section className="panel stack">
        <h2>Professional templates</h2>
        <p className="muted">Apply a configurable profile to the active workspace (idempotent seed).</p>
        <div className="list">
          {templates.map((t) => (
            <div className="list-item" key={t.key}>
              <div>
                <strong>{t.name}</strong>
                <p className="muted">{t.description}</p>
              </div>
              <button
                className="btn ghost"
                type="button"
                disabled={!activeWorkspaceId}
                onClick={async () => {
                  if (!activeWorkspaceId) return;
                  try {
                    await api.applyWorkspaceTemplate(token, activeWorkspaceId, t.key);
                    setTemplateMsg(`Applied ${t.name}`);
                    setError(null);
                  } catch (err) {
                    setError(err instanceof Error ? err.message : "Template apply failed");
                  }
                }}
              >
                Apply
              </button>
            </div>
          ))}
        </div>
        {templateMsg && <p className="muted">{templateMsg}</p>}
      </section>

      <section className="panel stack">
        <div className="panel-header">
          <div>
            <span className="section-kicker">INTEGRATIONS</span>
            <h2>Optional connections</h2>
          </div>
        </div>
        <p className="muted">
          ICS file/feed adapters work locally. Google/Outlook OAuth activate only when you set client credentials.
          No links to other Abhi* products. Core calendar keeps working if you disable an integration.
        </p>
        {!activeWorkspaceId && <p className="muted">Select a workspace to manage integrations.</p>}
        <div className="list">
          {integrations.map((i) => (
            <div className="list-item" key={i.key}>
              <div>
                <strong>{i.displayName}</strong>
                <p className="muted">{i.description}</p>
                <p className="muted">{i.localOnly ? "Local / file" : "OAuth external"} · optional</p>
              </div>
              <div className="row" style={{ gap: 8 }}>
                {!i.localOnly && (
                  <>
                    <button
                      className="btn secondary"
                      type="button"
                      disabled={!activeWorkspaceId || icsBusy}
                      onClick={async () => {
                        if (!activeWorkspaceId) return;
                        try {
                          const start = await api.startOAuth(token, activeWorkspaceId, i.key);
                          if (!start.credentialsConfigured || !start.authorizationUrl) {
                            setIcsMsg(
                              `${i.displayName} needs PREMIUM + OAuth client credentials before Connect works.`,
                            );
                            return;
                          }
                          window.location.href = start.authorizationUrl;
                        } catch (err) {
                          setError(err instanceof Error ? err.message : "OAuth start failed");
                        }
                      }}
                    >
                      Connect
                    </button>
                    <button
                      className="btn ghost"
                      type="button"
                      disabled={!activeWorkspaceId || icsBusy}
                      onClick={async () => {
                        if (!activeWorkspaceId) return;
                        setIcsBusy(true);
                        try {
                          const result = await api.syncOAuthCalendar(token, activeWorkspaceId, i.key);
                          setIcsMsg(result.message);
                          setError(null);
                        } catch (err) {
                          setError(err instanceof Error ? err.message : "OAuth sync failed");
                        } finally {
                          setIcsBusy(false);
                        }
                      }}
                    >
                      Sync
                    </button>
                  </>
                )}
                <button
                  className="btn ghost"
                  type="button"
                  disabled={!activeWorkspaceId || icsBusy}
                  onClick={async () => {
                    if (!activeWorkspaceId) return;
                    try {
                      const updated = await api.setIntegrationEnabled(token, activeWorkspaceId, i.key, !i.enabled);
                      setIntegrations((prev) => prev.map((x) => (x.key === i.key ? { ...x, ...updated } : x)));
                      setError(null);
                    } catch (err) {
                      setError(err instanceof Error ? err.message : "Failed to update integration");
                    }
                  }}
                >
                  {i.enabled ? "Disable" : "Enable"}
                </button>
              </div>
            </div>
          ))}
        </div>

        <div className="stack">
          <label className="field">
            <span>Remote ICS / webcal feed URL</span>
            <input
              value={feedUrl}
              onChange={(e) => setFeedUrl(e.target.value)}
              placeholder="https://…/basic.ics or webcal://…"
            />
          </label>
          <div className="row" style={{ flexWrap: "wrap", gap: 8 }}>
            <button
              className="btn secondary"
              type="button"
              disabled={!activeWorkspaceId || icsBusy || !feedUrl.trim()}
              onClick={async () => {
                if (!activeWorkspaceId) return;
                setIcsBusy(true);
                try {
                  await api.setIcsFeedUrl(token, activeWorkspaceId, feedUrl.trim());
                  const result = await api.syncIcsFeed(token, activeWorkspaceId);
                  setIcsMsg(result.message);
                  setIntegrations(await api.listIntegrations(token, activeWorkspaceId));
                  setError(null);
                } catch (err) {
                  setError(err instanceof Error ? err.message : "Feed sync failed");
                } finally {
                  setIcsBusy(false);
                }
              }}
            >
              Save &amp; sync feed
            </button>
          </div>
        </div>

        <div className="row" style={{ flexWrap: "wrap", gap: 8 }}>
          <button
            className="btn secondary"
            type="button"
            disabled={!activeWorkspaceId || icsBusy}
            onClick={async () => {
              if (!activeWorkspaceId) return;
              setIcsBusy(true);
              setIcsMsg(null);
              try {
                const text = await api.exportIcs(token, activeWorkspaceId);
                const blob = new Blob([text], { type: "text/calendar" });
                const url = URL.createObjectURL(blob);
                const a = document.createElement("a");
                a.href = url;
                a.download = "abhios-calendar.ics";
                a.click();
                URL.revokeObjectURL(url);
                setIcsMsg("Downloaded abhios-calendar.ics");
              } catch (err) {
                setError(err instanceof Error ? err.message : "ICS export failed");
              } finally {
                setIcsBusy(false);
              }
            }}
          >
            Export calendar (.ics)
          </button>
          <label className="btn ghost" style={{ cursor: activeWorkspaceId ? "pointer" : "not-allowed" }}>
            Import calendar (.ics)
            <input
              type="file"
              accept=".ics,text/calendar"
              style={{ display: "none" }}
              disabled={!activeWorkspaceId || icsBusy}
              onChange={async (e) => {
                const file = e.target.files?.[0];
                e.target.value = "";
                if (!file || !activeWorkspaceId) return;
                setIcsBusy(true);
                setIcsMsg(null);
                try {
                  const text = await file.text();
                  const result = await api.importIcs(token, activeWorkspaceId, text);
                  setIcsMsg(`Imported ${result.imported} event(s)` + (result.skipped ? `, skipped ${result.skipped}` : ""));
                  const list = await api.listIntegrations(token, activeWorkspaceId);
                  setIntegrations(list);
                  setError(null);
                } catch (err) {
                  setError(err instanceof Error ? err.message : "ICS import failed");
                } finally {
                  setIcsBusy(false);
                }
              }}
            />
          </label>
        </div>
        {icsMsg && <p className="muted">{icsMsg}</p>}
      </section>

      <section className="panel stack">
        <div className="panel-header">
          <div>
            <span className="section-kicker">PLAN</span>
            <h2>Subscription &amp; entitlements</h2>
          </div>
          <span className="pill">{plan}</span>
        </div>
        <p className="muted">
          Local billing adapter — no payment processor required for self-host. Upgrade plans to unlock org
          tenants and OAuth calendar sync.
        </p>
        <p className="muted">Features: {planFeatures.length ? planFeatures.join(", ") : "core"}</p>
        <div className="row" style={{ flexWrap: "wrap", gap: 8 }}>
          {["FREE", "PRO", "PREMIUM"].map((p) => (
            <button
              key={p}
              className={`btn${plan === p ? "" : " secondary"}`}
              type="button"
              onClick={async () => {
                try {
                  const s = await api.changePlan(token, p);
                  setPlan(s.plan);
                  setPlanFeatures(s.features);
                  setError(null);
                } catch (err) {
                  setError(err instanceof Error ? err.message : "Plan change failed");
                }
              }}
            >
              {p}
            </button>
          ))}
        </div>
        <label className="field">
          <span>Create organization (PRO+)</span>
          <input value={orgName} onChange={(e) => setOrgName(e.target.value)} placeholder="Acme Ops" />
        </label>
        <button
          className="btn secondary"
          type="button"
          disabled={!orgName.trim()}
          onClick={async () => {
            try {
              await api.createTenant(token, orgName.trim());
              setOrgName("");
              setInviteMsg("Organization created");
              setError(null);
            } catch (err) {
              setError(err instanceof Error ? err.message : "Org create failed");
            }
          }}
        >
          Create org
        </button>
      </section>

      <section className="panel stack">
        <h2>Invite collaborators</h2>
        <p className="muted">Share the active workspace (FREE allows up to 3 members).</p>
        <label className="field">
          <span>Email</span>
          <input
            type="email"
            value={inviteEmail}
            onChange={(e) => setInviteEmail(e.target.value)}
            placeholder="teammate@example.com"
          />
        </label>
        <button
          className="btn"
          type="button"
          disabled={!activeWorkspaceId || !inviteEmail.trim()}
          onClick={async () => {
            if (!activeWorkspaceId) return;
            try {
              const inv = await api.inviteToWorkspace(token, activeWorkspaceId, inviteEmail.trim());
              setInviteMsg(`Invite token (share securely): ${inv.token}`);
              setInviteEmail("");
              setError(null);
            } catch (err) {
              setError(err instanceof Error ? err.message : "Invite failed");
            }
          }}
        >
          Send invite
        </button>
        <label className="field">
          <span>Accept invite token</span>
          <input
            value={inviteToken}
            onChange={(e) => setInviteToken(e.target.value)}
            placeholder="Paste invite token"
          />
        </label>
        <button
          className="btn secondary"
          type="button"
          disabled={!inviteToken.trim()}
          onClick={async () => {
            try {
              await api.acceptInvite(token, inviteToken.trim());
              const list = await api.listWorkspaces(token);
              setWorkspaces(list);
              setInviteToken("");
              setInviteMsg("Invite accepted — workspace available in the switcher");
              setError(null);
            } catch (err) {
              setError(err instanceof Error ? err.message : "Accept invite failed");
            }
          }}
        >
          Accept invite
        </button>
        {inviteMsg && <p className="muted">{inviteMsg}</p>}
      </section>

      <section className="panel stack">
        <h2>Account</h2>
        <div className="row" style={{ flexWrap: "wrap", gap: 8 }}>
          <button
            className="btn secondary"
            type="button"
            onClick={async () => {
              try {
                const payload = await api.exportAccount(token);
                setExportPreview(JSON.stringify(payload, null, 2));
              } catch (err) {
                setError(err instanceof Error ? err.message : "Account export failed");
              }
            }}
          >
            Export all my data
          </button>
          <button
            className="btn ghost"
            type="button"
            onClick={async () => {
              if (!window.confirm("Delete your AbhiOS account and anonymize it? This cannot be undone.")) return;
              try {
                await api.deleteAccount(token);
                clear();
              } catch (err) {
                setError(err instanceof Error ? err.message : "Delete failed");
              }
            }}
          >
            Delete account
          </button>
        </div>
      </section>

      <section className="panel stack">
        <h2>Your workspaces</h2>
        <div className="list">
          {workspaces.map((w) => (
            <div className="list-item" key={w.id}>
              <div className="stack" style={{ flex: 1, gap: 8 }}>
                <div className="row">
                  <span className="workspace-dot" style={{ background: w.color || "#2F6F68" }} />
                  <strong>{w.name}</strong>
                  <span className="muted">{w.slug}</span>
                </div>
                <div className="row" style={{ flexWrap: "wrap", gap: 8 }}>
                  <input
                    value={renameDrafts[w.id] ?? w.name}
                    onChange={(e) => setRenameDrafts((prev) => ({ ...prev, [w.id]: e.target.value }))}
                    aria-label={`Rename ${w.name}`}
                  />
                  <button
                    className="btn secondary"
                    type="button"
                    onClick={async () => {
                      const nextName = (renameDrafts[w.id] ?? w.name).trim();
                      if (!nextName) return;
                      try {
                        await api.updateWorkspace(token, w.id, {
                          name: nextName,
                          description: w.description,
                          color: w.color,
                        });
                        const list = await api.listWorkspaces(token);
                        setWorkspaces(list);
                        setError(null);
                      } catch (err) {
                        setError(err instanceof Error ? err.message : "Rename failed");
                      }
                    }}
                  >
                    Rename
                  </button>
                  <button
                    className="btn ghost"
                    type="button"
                    onClick={async () => {
                      if (!window.confirm(`Archive workspace “${w.name}”?`)) return;
                      try {
                        await api.updateWorkspace(token, w.id, {
                          name: w.name,
                          description: w.description,
                          color: w.color,
                          archived: true,
                        });
                        const list = await api.listWorkspaces(token);
                        setWorkspaces(list);
                      } catch (err) {
                        setError(err instanceof Error ? err.message : "Archive failed");
                      }
                    }}
                  >
                    Archive
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
        <button className="btn secondary" type="button" onClick={onExport} disabled={!activeWorkspaceId}>
          Export active workspace (JSON)
        </button>
        {exportPreview && (
          <pre
            style={{
              overflow: "auto",
              maxHeight: "18rem",
              background: "var(--bg)",
              padding: "1rem",
              borderRadius: "var(--radius-sm)",
              border: "1px solid var(--line)",
              fontFamily: "var(--font-mono)",
              fontSize: "0.8rem",
            }}
          >
            {exportPreview}
          </pre>
        )}
      </section>

      {error && <p className="error">{error}</p>}
    </div>
  );
}
