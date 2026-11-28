import { Link } from "react-router-dom";
import { Icon, type IconName } from "./Icon";
import { openPomodoroWindow } from "../lib/pomodoroWindow";

const items: { to?: string; label: string; hint: string; icon: IconName; onClick?: () => void }[] = [
  { to: "/inbox", label: "Capture", hint: "Park a thought", icon: "inbox" },
  { to: "/tasks", label: "Tasks", hint: "Do the next thing", icon: "tasks" },
  { to: "/calendar", label: "Plan", hint: "Protect focus time", icon: "calendar" },
  { label: "Focus", hint: "Start a Pomodoro", icon: "timer", onClick: () => openPomodoroWindow() },
];

export function QuickStart() {
  return (
    <nav className="quick-start" aria-label="Quick start">
      {items.map((item) =>
        item.to ? (
          <Link key={item.label} className="quick-start-card" to={item.to}>
            <span className="quick-start-icon">
              <Icon name={item.icon} size={18} />
            </span>
            <span>
              <b>{item.label}</b>
              <small>{item.hint}</small>
            </span>
          </Link>
        ) : (
          <button key={item.label} className="quick-start-card" type="button" onClick={item.onClick}>
            <span className="quick-start-icon">
              <Icon name={item.icon} size={18} />
            </span>
            <span>
              <b>{item.label}</b>
              <small>{item.hint}</small>
            </span>
          </button>
        ),
      )}
    </nav>
  );
}
