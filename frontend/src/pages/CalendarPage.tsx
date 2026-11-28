import { type FormEvent, useCallback, useEffect, useMemo, useState } from "react";
import { api, type CalendarEvent } from "../api/client";
import { useAuth } from "../store/auth";
import { useWorkspaceStore } from "../store/workspace";
import { EmptyState } from "../components/EmptyState";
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

function toLocalInput(iso: string) {
  const d = new Date(iso);
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

function startOfMonth(d: Date) {
  return new Date(d.getFullYear(), d.getMonth(), 1);
}

function daysInMonth(d: Date) {
  return new Date(d.getFullYear(), d.getMonth() + 1, 0).getDate();
}

export function CalendarPage() {
  const token = useAuth((s) => s.token)!;
  const activeWorkspaceId = useWorkspaceStore((s) => s.activeWorkspaceId);
  const [cursor, setCursor] = useState(() => startOfMonth(new Date()));
  const [events, setEvents] = useState<CalendarEvent[]>([]);
  const [title, setTitle] = useState("");
  const [eventType, setEventType] = useState("FOCUS");
  const [startsAt, setStartsAt] = useState(defaultStart);
  const [endsAt, setEndsAt] = useState(defaultEnd);
  const [recurrence, setRecurrence] = useState("NONE");
  const [editing, setEditing] = useState<CalendarEvent | null>(null);
  const [error, setError] = useState<string | null>(null);

  const range = useMemo(() => {
    const start = new Date(cursor.getFullYear(), cursor.getMonth(), 1);
    const end = new Date(cursor.getFullYear(), cursor.getMonth() + 1, 1);
    return { start: start.toISOString(), end: end.toISOString() };
  }, [cursor]);

  const refresh = useCallback(async () => {
    if (!activeWorkspaceId) return;
    setEvents(await api.listCalendar(token, activeWorkspaceId, range.start, range.end));
  }, [token, activeWorkspaceId, range.start, range.end]);

  useEffect(() => {
    refresh().catch((err) => setError(err instanceof Error ? err.message : "Failed to load calendar"));
  }, [refresh]);

  function resetForm() {
    setTitle("");
    setEventType("FOCUS");
    setStartsAt(defaultStart());
    setEndsAt(defaultEnd());
    setRecurrence("NONE");
    setEditing(null);
  }

  function startEdit(ev: CalendarEvent) {
    setEditing(ev);
    setTitle(ev.title);
    setEventType(ev.eventType);
    setStartsAt(toLocalInput(ev.startsAt));
    setEndsAt(toLocalInput(ev.endsAt));
    setRecurrence(ev.recurrence ?? "NONE");
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    if (!activeWorkspaceId) return;
    try {
      const body = {
        title,
        startsAt: new Date(startsAt).toISOString(),
        endsAt: new Date(endsAt).toISOString(),
        eventType,
        recurrence,
      };
      if (editing) {
        await api.updateCalendarEvent(token, activeWorkspaceId, editing.id, body);
      } else {
        await api.createCalendarEvent(token, activeWorkspaceId, body);
      }
      resetForm();
      await refresh();
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Save failed");
    }
  }

  async function remove(ev: CalendarEvent) {
    if (!activeWorkspaceId) return;
    if (!window.confirm(`Delete “${ev.title}”?`)) return;
    await api.deleteCalendarEvent(token, activeWorkspaceId, ev.id);
    if (editing?.id === ev.id) resetForm();
    await refresh();
  }

  const cells = useMemo(() => {
    const firstDow = startOfMonth(cursor).getDay();
    const total = daysInMonth(cursor);
    const leading = Array.from({ length: firstDow }, () => null as number | null);
    const days = Array.from({ length: total }, (_, i) => i + 1);
    return [...leading, ...days];
  }, [cursor]);

  const eventsByDay = useMemo(() => {
    const map = new Map<number, CalendarEvent[]>();
    for (const ev of events) {
      const d = new Date(ev.startsAt);
      if (d.getMonth() !== cursor.getMonth() || d.getFullYear() !== cursor.getFullYear()) continue;
      const day = d.getDate();
      const list = map.get(day) ?? [];
      list.push(ev);
      map.set(day, list);
    }
    return map;
  }, [events, cursor]);

  if (!activeWorkspaceId) {
    return <div className="empty">Select a workspace for calendar planning.</div>;
  }

  const monthLabel = cursor.toLocaleString(undefined, { month: "long", year: "numeric" });

  return (
    <div className="stack">
      <PageHeader
        icon="calendar"
        kicker="PLAN"
        title="Calendar"
        subtitle="Block focus and meetings so Today can warn you when the day is overloaded."
      />
      {error && <p className="error">{error}</p>}

      <div className="panel row" style={{ justifyContent: "space-between", alignItems: "center" }}>
        <button
          className="btn ghost"
          type="button"
          onClick={() => setCursor(new Date(cursor.getFullYear(), cursor.getMonth() - 1, 1))}
        >
          Previous
        </button>
        <strong>{monthLabel}</strong>
        <button
          className="btn ghost"
          type="button"
          onClick={() => setCursor(new Date(cursor.getFullYear(), cursor.getMonth() + 1, 1))}
        >
          Next
        </button>
      </div>

      <div className="calendar-grid" role="grid" aria-label={`Calendar for ${monthLabel}`}>
        {["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"].map((d) => (
          <div key={d} className="calendar-dow">
            {d}
          </div>
        ))}
        {cells.map((day, idx) => (
          <div key={idx} className={`calendar-cell${day ? "" : " empty-cell"}`}>
            {day && (
              <>
                <span className="calendar-daynum">{day}</span>
                <div className="calendar-events">
                  {(eventsByDay.get(day) ?? []).slice(0, 3).map((ev) => (
                    <button
                      key={ev.id}
                      type="button"
                      className="calendar-chip"
                      title={ev.title}
                      onClick={() => startEdit(ev)}
                    >
                      {ev.title}
                    </button>
                  ))}
                  {(eventsByDay.get(day) ?? []).length > 3 && (
                    <span className="muted">+{(eventsByDay.get(day) ?? []).length - 3} more</span>
                  )}
                </div>
              </>
            )}
          </div>
        ))}
      </div>

      <form className="panel stack" onSubmit={onSubmit}>
        <label className="field">
          <span>{editing ? "Edit event" : "New block"}</span>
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
          <label className="field" style={{ flex: 1 }}>
            <span>Repeat</span>
            <select value={recurrence} onChange={(e) => setRecurrence(e.target.value)} disabled={!!editing}>
              {["NONE", "DAILY", "WEEKLY", "MONTHLY"].map((r) => (
                <option key={r} value={r}>
                  {r}
                </option>
              ))}
            </select>
          </label>
        </div>
        <div className="row">
          <button className="btn" type="submit">
            {editing ? "Save event" : "Add block"}
          </button>
          {editing && (
            <button className="btn ghost" type="button" onClick={resetForm}>
              Cancel edit
            </button>
          )}
        </div>
      </form>

      <section className="list">
        {events.length === 0 && (
          <EmptyState
            icon="calendar"
            title="No events this month"
            hint="Add a focus or meeting block so the month has a shape."
          />
        )}
        {events.map((ev) => (
          <div className="list-item" key={ev.id}>
            <div>
              <strong>{ev.title}</strong>
              <p className="muted">
                {ev.eventType}
                {ev.recurrence && ev.recurrence !== "NONE" ? ` · ${ev.recurrence}` : ""} ·{" "}
                {new Date(ev.startsAt).toLocaleString()} → {new Date(ev.endsAt).toLocaleString()}
              </p>
            </div>
            <div className="row">
              <button className="btn ghost" type="button" onClick={() => startEdit(ev)}>
                Edit
              </button>
              <button className="btn ghost" type="button" onClick={() => remove(ev)}>
                Delete
              </button>
            </div>
          </div>
        ))}
      </section>
    </div>
  );
}
