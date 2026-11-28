import { type FormEvent, useState } from "react";
import { api } from "../api/client";
import { AbhiOSMark } from "../components/Icon";
import { useAuth } from "../store/auth";

export function AuthPage() {
  const setAuth = useAuth((s) => s.setAuth);
  const [mode, setMode] = useState<"login" | "register">("register");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [displayName, setDisplayName] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const res =
        mode === "register"
          ? await api.register({ email, password, displayName })
          : await api.login({ email, password });
      setAuth(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Authentication failed");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-screen">
      <form className="panel auth-card stack" onSubmit={onSubmit}>
        <div className="brand-mark-wrap">
          <AbhiOSMark />
          <span>AbhiOS</span>
        </div>
        <span className="section-kicker">PERSONAL OPERATING SYSTEM</span>
        <h1 style={{ fontSize: "28px", marginTop: "4px" }}>Your life. Your work. Your growth.</h1>
        <p className="muted">A calm command center. Start locally — no paid AI required.</p>
        {mode === "register" && (
          <label className="field">
            <span>Display name</span>
            <input value={displayName} onChange={(e) => setDisplayName(e.target.value)} required maxLength={200} />
          </label>
        )}
        <label className="field">
          <span>Email</span>
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        <label className="field">
          <span>Password</span>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={8}
          />
        </label>
        {error && <p className="error">{error}</p>}
        <div className="row">
          <button className="btn" type="submit" disabled={busy}>
            {busy ? "Working…" : mode === "register" ? "Create account" : "Sign in"}
          </button>
          <button
            className="btn secondary"
            type="button"
            onClick={() => setMode(mode === "register" ? "login" : "register")}
          >
            {mode === "register" ? "Have an account?" : "Need an account?"}
          </button>
        </div>
      </form>
    </div>
  );
}
