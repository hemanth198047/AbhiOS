import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import { Icon, type IconName } from "./Icon";

export function EmptyState({
  icon = "spark",
  title,
  hint,
  actionLabel,
  actionTo,
  onAction,
}: {
  icon?: IconName;
  title: string;
  hint: string;
  actionLabel?: string;
  actionTo?: string;
  onAction?: () => void;
}) {
  let action: ReactNode = null;
  if (actionLabel && actionTo) {
    action = (
      <Link className="btn" to={actionTo}>
        {actionLabel}
      </Link>
    );
  } else if (actionLabel && onAction) {
    action = (
      <button className="btn" type="button" onClick={onAction}>
        {actionLabel}
      </button>
    );
  }

  return (
    <div className="empty-state">
      <span className="empty-state-icon" aria-hidden="true">
        <Icon name={icon} size={22} />
      </span>
      <strong>{title}</strong>
      <p>{hint}</p>
      {action}
    </div>
  );
}
