import { type FormEvent, useMemo, useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { AbhiOSMark, Icon, type IconName } from "./Icon";

const primaryNav: { to: string; label: string; icon: IconName; end?: boolean }[] = [
  { to: "/", label: "Today", icon: "home", end: true },
  { to: "/calendar", label: "Plan", icon: "calendar" },
  { to: "/goals", label: "Goals", icon: "target" },
  { to: "/habits", label: "Habits", icon: "habit" },
  { to: "/journal", label: "Reflections", icon: "reflect" },
];

const captureNav: { to: string; label: string; icon: IconName; dot?: string }[] = [
  { to: "/inbox", label: "Inbox", icon: "inbox", dot: "coral" },
  { to: "/tasks", label: "Tasks", icon: "tasks", dot: "mint" },
  { to: "/projects", label: "Projects", icon: "projects", dot: "yellow" },
];

const moreNav: { to: string; label: string; icon: IconName; dot?: string }[] = [
  { to: "/growth", label: "Growth", icon: "growth", dot: "lavender" },
  { to: "/pro", label: "Professional", icon: "pro", dot: "coral" },
  { to: "/notes", label: "Notes", icon: "notes", dot: "blue" },
  { to: "/learning", label: "Learning", icon: "learning", dot: "mint" },
  { to: "/reviews", label: "Reviews", icon: "reviews", dot: "yellow" },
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
  const { displayName, clear } = useAuth();
  const { workspaces, activeWorkspaceId, setActiveWorkspaceId } = useWorkspaceStore();
  const active = workspaces.find((w) => w.id === activeWorkspaceId);
  const [query, setQuery] = useState("");

  const greetingName = useMemo(() => displayName?.split(/\s+/)[0] ?? "there", [displayName]);

  function onSearch(e: FormEvent) {
    e.preventDefault();
    const q = query.trim();
    navigate(q ? `/search?q=${encodeURIComponent(q)}` : "/search");
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <AbhiOSMark />
          <span>AbhiOS</span>
        </div>

        <div className="workspace-switcher">
          <span className="avatar">{initials(displayName)}</span>
          <span className="workspace-meta">
            <b>{displayName ?? "You"}</b>
            <small>{active?.name ?? "Select workspace"}</small>
          </span>
          <Icon name="chevron" size={14} />
          <select
            aria-label="Workspace"
            value={activeWorkspaceId ?? ""}
            onChange={(e) => setActiveWorkspaceId(e.target.value || null)}
          >
            {workspaces.map((w) => (
              <option key={w.id} value={w.id}>
                {w.name}
              </option>
            ))}
          </select>
        </div>

        <nav className="primary-nav" aria-label="Primary">
          <span className="nav-label">Workspace</span>
          {primaryNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
            >
              <Icon name={item.icon} size={18} />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-section">
          <span className="nav-label">Capture</span>
          {captureNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
            >
              {item.dot ? <i className={`area-dot ${item.dot}`} /> : <Icon name={item.icon} size={16} />}
              <span>{item.label}</span>
            </NavLink>
          ))}
        </div>

        <div className="sidebar-section">
          <span className="nav-label">More</span>
          {moreNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
            >
              {item.dot ? <i className={`area-dot ${item.dot}`} /> : <Icon name={item.icon} size={16} />}
              <span>{item.label}</span>
            </NavLink>
          ))}
        </div>

        <div className="sidebar-note">
          <AbhiOSMark />
          <p>“Direction matters more than speed.”</p>
          <small>Your reminder</small>
        </div>

        <div className="sidebar-footer">
          <button className="sign-out-link" type="button" onClick={clear}>
            Sign out · {greetingName}
          </button>
        </div>
      </aside>

      <div className="app-content">
        <header className="topbar">
          <button className="mobile-brand" type="button" onClick={() => navigate("/")}>
            <AbhiOSMark />
            <span>AbhiOS</span>
          </button>
          <form className="search" onSubmit={onSearch}>
            <Icon name="search" size={18} />
            <input
              aria-label="Search"
              placeholder="Search anything…"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
            <kbd>⌘ K</kbd>
          </form>
          <div className="topbar-actions">
            <button className="icon-button" type="button" aria-label="Search page" onClick={() => navigate("/search")}>
              <Icon name="bell" size={19} />
            </button>
            <span className="topbar-divider" />
            <button className="user-button" type="button" onClick={() => navigate("/settings")}>
              <span className="avatar">{initials(displayName)}</span>
              <Icon name="chevron" size={13} />
            </button>
          </div>
        </header>

        <main className="main page-enter">
          {workspaces.length === 0 ? (
            <div className="panel stack">
              <span className="section-kicker">GETTING STARTED</span>
              <h1 style={{ fontSize: 28 }}>Create your first workspace</h1>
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
            <Icon name={item.icon} size={20} />
            <span>{item.label}</span>
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
