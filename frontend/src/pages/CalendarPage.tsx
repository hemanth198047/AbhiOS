import { type FormEvent, useCallback, useEffect, useState } from "react";
import { api, type CalendarEvent } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { PageHeader } from "../components/PageHeader";

function defaultStart() {
  const d = new Date();
  d.setMinutes(0, 0, 0);
  d.setHours(d.getHours() + 1);
  return d.toISOString().slice(0, 16);
}

function defaultEnd() {
  const d = new Date();
  d.setMinutes(0, 0, 0);
  d.setHours(d.getHours() + 2);
  return d.toISOString().slice(0, 16);
}

export function CalendarPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [events, setEvents] = useState<CalendarEvent[]>([]);
  const [title, setTitle] = useState("");
  const [eventType, setEventType] = useState("FOCUS");
  const [startsAt, setStartsAt] = useState(defaultStart);
  const [endsAt, setEndsAt] = useState(defaultEnd);
  const [error, setError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setEvents(await api.listCalendar(token, activeWorkspaceId));
  }, [token, activeWorkspaceId]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load calendar"));
  }, [refresh]);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      await api.createCalendarEvent(token, activeWorkspaceId, {
        title,
        startsAt: new Date(startsAt).toISOString(),
        endsAt: new Date(endsAt).toISOString(),
        eventType,
      });
      setTitle("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Create failed");
    }
  }

  if (!activeWorkspaceId) {
    return <div className="empty">Select a workspace for calendar planning.</div>;
  }

  return (
    <div className="stack">
      <PageHeader kicker="PLAN" title="Calendar" subtitle="Time blocks and meetings for the active workspace (next 7 days)." />
      {error && <p className="error">{error}</p>}

      <form className="panel stack" onSubmit={onCreate}>
        <label className="field">
          <span>Title</span>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>
        <div className="row">
          <label className="field" style={{ flex: 1 }}>
            <span>Type</span>
            <select value={eventType} onChange={(e) => setEventType(e.target.value)}>
              {["FOCUS", "MEETING", "EVENT", "BUFFER", "PERSONAL"].map((t) => (
                <option key={t} value={t}>
                  {t}
                </option>
              ))}
            </select>
          </label>
          <label className="field" style={{ flex: 1 }}>
            <span>Starts</span>
            <input type="datetime-local" value={startsAt} onChange={(e) => setStartsAt(e.target.value)} required />
          </label>
          <label className="field" style={{ flex: 1 }}>
            <span>Ends</span>
            <input type="datetime-local" value={endsAt} onChange={(e) => setEndsAt(e.target.value)} required />
          </label>
        </div>
        <button className="btn" type="submit">
          Add block
        </button>
      </form>

      <section className="list">
        {events.length === 0 && <div className="empty">No events in the next week.</div>}
        {events.map((ev) => (
          <div className="list-item" key={ev.id}>
            <div>
              <strong>{ev.title}</strong>
              <p className="muted">
                {ev.eventType} · {new Date(ev.startsAt).toLocaleString()} → {new Date(ev.endsAt).toLocaleString()}
              </p>
            </div>
          </div>
        ))}
      </section>
    </div>
  );
}
