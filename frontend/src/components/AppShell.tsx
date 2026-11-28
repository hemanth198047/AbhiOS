import { type FormEvent, useEffect, useMemo, useRef, useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { openPomodoroWindow } from "../lib/pomodoroWindow";
import { getStoredTheme, toggleTheme } from "../lib/theme";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { AbhiOSMark, Icon, type IconName } from "./Icon";
import { api } from "../api/client";

const primaryNav: { to: string; label: string; icon: IconName; end?: boolean }[] = [
  { to: "/", label: "Today", icon: "home", end: true },
  { to: "/calendar", label: "Plan", icon: "calendar" },
  { to: "/goals", label: "Goals", icon: "target" },
  { to: "/habits", label: "Habits", icon: "habit" },
  { to: "/journal", label: "Reflections", icon: "reflect" },
];

const captureNav: { to: string; label: string; icon: IconName }[] = [
  { to: "/inbox", label: "Inbox", icon: "inbox" },
  { to: "/tasks", label: "Tasks", icon: "tasks" },
  { to: "/projects", label: "Projects", icon: "projects" },
];

const moreNav: { to: string; label: string; icon: IconName }[] = [
  { to: "/growth", label: "Growth", icon: "growth" },
  { to: "/pro", label: "Professional", icon: "pro" },
  { to: "/notes", label: "Notes", icon: "notes" },
  { to: "/learning", label: "Learning", icon: "learning" },
  { to: "/life/finance", label: "Life areas", icon: "heart" },
  { to: "/memory", label: "AI memory", icon: "notes" },
  { to: "/reviews", label: "Reviews", icon: "reviews" },
  { to: "/settings", label: "Settings", icon: "settings" },
];

const mobileNav = primaryNav;

function initials(name: string | null | undefined) {
  if (!name) return "AO";
  return name
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase() ?? "")
    .join("");
}

export function AppShell() {
  const navigate = useNavigate();
  const { displayName, email, clear } = useAuth();
  const { workspaces, activeWorkspaceId, setActiveWorkspaceId } = useWorkspaceStore();
  const token = useAuth((s) => s.token);
  const [query, setQuery] = useState("");
  const [profileOpen, setProfileOpen] = useState(false);
  const [theme, setTheme] = useState(getStoredTheme);
  const [notifCount, setNotifCount] = useState(0);
  const [inboxCount, setInboxCount] = useState(0);
  const [onboarding, setOnboarding] = useState<{
    completed: boolean;
    steps: { key: string; label: string; done: boolean }[];
  } | null>(null);
  const profileRef = useRef<HTMLDivElement>(null);
  const searchInputRef = useRef<HTMLInputElement>(null);

  const greetingName = useMemo(() => displayName?.split(/\s+/)[0] ?? "there", [displayName]);

  useEffect(() => {
    if (!token) return;
    api
      .onboarding(token)
      .then(setOnboarding)
      .catch(() => undefined);
  }, [token]);

  useEffect(() => {
    if (!token) return;
    const ids = activeWorkspaceId ? [activeWorkspaceId] : undefined;
    api
      .notifications(token, ids)
      .then((n) => setNotifCount(n.count))
      .catch(() => undefined);
    api
      .listInbox(token)
      .then((items) => setInboxCount(items.length))
      .catch(() => undefined);
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    function onKey(e: KeyboardEvent) {
      const meta = e.metaKey || e.ctrlKey;
      if (meta && e.key.toLowerCase() === "k") {
        e.preventDefault();
        searchInputRef.current?.focus();
        searchInputRef.current?.select();
      }
    }
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, []);

  useEffect(() => {
    if (!profileOpen) return;
    function onDocClick(e: MouseEvent) {
      if (profileRef.current && !profileRef.current.contains(e.target as Node)) {
        setProfileOpen(false);
      }
    }
    function onKey(e: KeyboardEvent) {
      if (e.key === "Escape") setProfileOpen(false);
    }
    document.addEventListener("mousedown", onDocClick);
    document.addEventListener("keydown", onKey);
    return () => {
      document.removeEventListener("mousedown", onDocClick);
      document.removeEventListener("keydown", onKey);
    };
  }, [profileOpen]);

  function onSearch(e: FormEvent) {
    e.preventDefault();
    const q = query.trim();
    navigate(q ? `/search?q=${encodeURIComponent(q)}` : "/search");
  }

  return (
    <div className="app-shell">
      <a className="skip-link" href="#main-content">
        Skip to main content
      </a>

      <aside className="sidebar" aria-label="Application">
        <div className="brand">
          <AbhiOSMark />
          <span>AbhiOS</span>
        </div>

        <div className="workspace-switcher">
          <span className="avatar" aria-hidden="true">
            {initials(displayName)}
          </span>
          <span className="workspace-meta">
            <b title={displayName ?? undefined}>{displayName ?? "You"}</b>
            <label className="workspace-select-label">
              <span className="visually-hidden">Active workspace</span>
              <select
                aria-label="Active workspace"
                value={activeWorkspaceId ?? ""}
                onChange={(e) => setActiveWorkspaceId(e.target.value || null)}
              >
                {workspaces.length === 0 && <option value="">No workspace yet</option>}
                {workspaces.map((w) => (
                  <option key={w.id} value={w.id}>
                    {w.name}
                  </option>
                ))}
              </select>
            </label>
          </span>
        </div>

        <nav className="primary-nav" aria-label="Workspace">
          <span className="nav-label" id="nav-workspace">
            Workspace
          </span>
          {primaryNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
            >
              <Icon name={item.icon} size={20} />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <nav className="sidebar-section" aria-label="Capture">
          <span className="nav-label">Capture</span>
          {captureNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
            >
              <Icon name={item.icon} size={20} />
              <span>{item.label}</span>
              {item.to === "/inbox" && inboxCount > 0 && (
                <i className="nav-badge" aria-label={`${inboxCount} open inbox items`}>
                  {inboxCount > 99 ? "99+" : inboxCount}
                </i>
              )}
            </NavLink>
          ))}
        </nav>

        <nav className="sidebar-section" aria-label="More">
          <span className="nav-label">More</span>
          {moreNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
            >
              <Icon name={item.icon} size={20} />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-note">
          <AbhiOSMark />
          <p>“Direction matters more than speed.”</p>
          <small>Your reminder</small>
        </div>

        <div className="sidebar-footer">
          <button className="sign-out-link" type="button" onClick={() => openPomodoroWindow()}>
            <Icon name="timer" size={16} />
            Open Pomodoro window
          </button>
          <button className="sign-out-link" type="button" onClick={clear}>
            Sign out · {greetingName}
          </button>
        </div>
      </aside>

      <div className="app-content">
        <header className="topbar">
          <button className="mobile-brand" type="button" onClick={() => navigate("/")} aria-label="AbhiOS home">
            <AbhiOSMark />
            <span>AbhiOS</span>
          </button>
          <form className="search" role="search" onSubmit={onSearch}>
            <Icon name="search" size={20} />
            <input
              ref={searchInputRef}
              aria-label="Search AbhiOS"
              placeholder="Search anything…"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
            <kbd aria-hidden="true">⌘ K</kbd>
          </form>
          <div className="topbar-actions">
            <button
              className="icon-button"
              type="button"
              aria-label="Open Pomodoro timer in a separate window"
              title="Pomodoro"
              onClick={() => openPomodoroWindow()}
            >
              <Icon name="timer" size={20} />
            </button>
            <button
              className="icon-button"
              type="button"
              aria-label={notifCount ? `${notifCount} notifications` : "Open notifications"}
              title="Notifications"
              onClick={() => navigate("/notifications")}
            >
              <Icon name="bell" size={20} />
              {notifCount > 0 && <span className="notif-dot" aria-hidden="true" />}
            </button>
            <span className="topbar-divider" aria-hidden="true" />
            <div className="profile-menu" ref={profileRef}>
              <button
                className="user-button"
                type="button"
                aria-label="Open profile menu"
                aria-haspopup="menu"
                aria-expanded={profileOpen}
                onClick={() => setProfileOpen((v) => !v)}
              >
                <span className="avatar" aria-hidden="true">
                  {initials(displayName)}
                </span>
                <Icon name="chevron" size={14} />
              </button>
              {profileOpen && (
                <div className="profile-dropdown" role="menu">
                  <div className="profile-dropdown-head">
                    <strong>{displayName ?? "You"}</strong>
                    {email && <span className="muted">{email}</span>}
                  </div>
                  <button
                    type="button"
                    role="menuitem"
                    onClick={() => {
                      setTheme(toggleTheme());
                      setProfileOpen(false);
                    }}
                  >
                    Theme: {theme === "dark" ? "Dark" : "Light"}
                  </button>
                  <button
                    type="button"
                    role="menuitem"
                    onClick={() => {
                      setProfileOpen(false);
                      navigate("/settings");
                    }}
                  >
                    Settings
                  </button>
                  <button
                    type="button"
                    role="menuitem"
                    onClick={() => {
                      setProfileOpen(false);
                      navigate("/settings");
                    }}
                  >
                    AI &amp; integrations
                  </button>
                  <button
                    type="button"
                    role="menuitem"
                    className="danger-item"
                    onClick={() => {
                      setProfileOpen(false);
                      clear();
                      navigate("/auth", { replace: true });
                    }}
                  >
                    Sign out
                  </button>
                </div>
              )}
            </div>
          </div>
        </header>

        <main id="main-content" className="main page-enter" tabIndex={-1}>
          {onboarding && !onboarding.completed && (
            <div className="panel stack tone-mint onboarding-card" style={{ marginBottom: 16 }}>
              <span className="section-kicker">WELCOME</span>
              <h2 style={{ fontSize: "var(--text-xl)", margin: 0 }}>Getting started</h2>
              <ol className="onboarding-steps">
                {onboarding.steps.map((s) => (
                  <li key={s.key} className={s.done ? "is-done" : undefined}>
                    <span className="onboarding-check" aria-hidden="true">
                      {s.done ? "✓" : ""}
                    </span>
                    <span>{s.label}</span>
                  </li>
                ))}
              </ol>
              <button
                className="btn ghost"
                type="button"
                onClick={async () => {
                  if (!token) return;
                  await api.dismissOnboarding(token);
                  setOnboarding((o) => (o ? { ...o, completed: true } : o));
                }}
              >
                Dismiss
              </button>
            </div>
          )}
          {workspaces.length === 0 ? (
            <div className="panel stack tone-mint">
              <span className="section-kicker">GETTING STARTED</span>
              <h1 style={{ fontSize: "var(--text-2xl)", margin: 0 }}>Create your first workspace</h1>
              <p className="muted">
                Workspaces keep Personal, client, and project contexts separate. Open Settings to add one, or wait a
                moment while AbhiOS provisions your default space.
              </p>
              <button className="btn" type="button" onClick={() => navigate("/settings")}>
                Open Settings
              </button>
            </div>
          ) : (
            <Outlet />
          )}
        </main>
      </div>

      <nav className="mobile-nav" aria-label="Mobile">
        {mobileNav.map((item) => (
          <NavLink key={item.to} to={item.to} end={item.end} className={({ isActive }) => (isActive ? "active" : "")}>
            <Icon name={item.icon} size={22} />
            <span>{item.label}</span>
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
