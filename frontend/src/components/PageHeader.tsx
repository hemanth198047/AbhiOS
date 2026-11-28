import type { ReactNode } from "react";
import { Icon, type IconName } from "./Icon";

export function PageHeader({
  kicker,
  title,
  subtitle,
  actions,
  icon,
}: {
  kicker?: string;
  title: string;
  subtitle?: string;
  actions?: ReactNode;
  icon?: IconName;
}) {
  return (
    <div className="page-heading">
      <div className="page-heading-copy">
        {kicker && <span className="date-label">{kicker}</span>}
        <div className="page-heading-title-row">
          {icon && (
            <span className="page-heading-icon" aria-hidden="true">
              <Icon name={icon} size={22} />
            </span>
          )}
          <h1>{title}</h1>
        </div>
        {subtitle && <p>{subtitle}</p>}
      </div>
      {actions && <div className="heading-actions">{actions}</div>}
    </div>
  );
}
