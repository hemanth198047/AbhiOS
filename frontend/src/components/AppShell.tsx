import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";

export function AppShell() {
  const { displayName, clear } = useAuth();
  const { workspaces, activeWorkspaceId, setActiveWorkspaceId } = useWorkspaceStore();
  const active = workspaces.find((w) => w.id === activeWorkspaceId);

  return (
    <div className="app-shell" data-theme="light">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">AbhiOS</div>
          <p className="brand-tag">Command center</p>
        </div>

        <div className="stack">
          <label className="field">
            <span>Workspace</span>
            <select
              value={activeWorkspaceId ?? ""}
              onChange={(e) => setActiveWorkspaceId(e.target.value || null)}
            >
              {workspaces.map((w) => (
                <option key={w.id} value={w.id}>
                  {w.name}
                </option>
              ))}
            </select>
          </label>
          {active && (
            <div className="row">
              <span className="workspace-dot" style={{ background: active.color || "#2F6F68" }} />
              <span className="muted">{active.name}</span>
            </div>
          )}
        </div>

        <nav className="nav-list" aria-label="Primary">
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/" end>
            Today
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/inbox">
            Inbox
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/tasks">
            Tasks
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/projects">
            Projects
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/goals">
            Goals
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/calendar">
            Calendar
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/habits">
            Habits
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/journal">
            Journal
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/growth">
            Growth
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/pro">
            Professional
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/notes">
            Notes
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/learning">
            Learning
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/reviews">
            Reviews
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/search">
            Search
          </NavLink>
          <NavLink className={({ isActive }) => `nav-link${isActive ? " active" : ""}`} to="/settings">
            Settings
          </NavLink>
        </nav>

        <div style={{ marginTop: "auto" }} className="stack">
          <p className="muted">{displayName}</p>
          <button className="btn secondary" type="button" onClick={clear}>
            Sign out
          </button>
        </div>
      </aside>
      <main className="main page-enter">
        <Outlet />
      </main>
    </div>
  );
}
