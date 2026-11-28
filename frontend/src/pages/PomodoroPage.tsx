import { useEffect, useMemo, useRef, useState } from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../store/auth";
import "../styles/pomodoro.css";

type Phase = "focus" | "shortBreak" | "longBreak";

type PomodoroState = {
  phase: Phase;
  running: boolean;
  /** Absolute end time while running; null when paused/idle. */
  endsAt: number | null;
  remainingMs: number;
  /** Completed focus tomatoes in the current set of 4. */
  setCount: number;
  /** Lifetime completed focus tomatoes (this browser). */
  totalCount: number;
};

const FOCUS_MS = 25 * 60 * 1000;
const SHORT_BREAK_MS = 5 * 60 * 1000;
const LONG_BREAK_MS = 15 * 60 * 1000;
const SET_SIZE = 4;
const STORAGE_KEY = "abhios-pomodoro";

const PHASE_MS: Record<Phase, number> = {
  focus: FOCUS_MS,
  shortBreak: SHORT_BREAK_MS,
  longBreak: LONG_BREAK_MS,
};

const PHASE_LABEL: Record<Phase, string> = {
  focus: "Focus",
  shortBreak: "Short break",
  longBreak: "Long break",
};

function defaultState(): PomodoroState {
  return {
    phase: "focus",
    running: false,
    endsAt: null,
    remainingMs: FOCUS_MS,
    setCount: 0,
    totalCount: 0,
  };
}

function loadState(): PomodoroState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultState();
    const parsed = JSON.parse(raw) as PomodoroState;
    if (parsed.running && parsed.endsAt) {
      const left = Math.max(0, parsed.endsAt - Date.now());
      return { ...parsed, remainingMs: left, running: left > 0, endsAt: left > 0 ? parsed.endsAt : null };
    }
    return { ...defaultState(), ...parsed, running: false, endsAt: null };
  } catch {
    return defaultState();
  }
}

function saveState(state: PomodoroState) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

function formatTime(ms: number) {
  // Floor so a freshly wound 25:00.0 never displays as 25:01 from ceil rounding.
  const total = Math.max(0, Math.floor(ms / 1000));
  const m = Math.floor(total / 60);
  const s = total % 60;
  return `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
}

function playTomatoRing() {
  try {
    const ctx = new AudioContext();
    const now = ctx.currentTime;
    // Two warm "kitchen timer" tones
    ;[523.25, 659.25, 783.99].forEach((freq, i) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = "sine";
      osc.frequency.value = freq;
      gain.gain.setValueAtTime(0.0001, now);
      gain.gain.exponentialRampToValueAtTime(0.18, now + 0.02 + i * 0.08);
      gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.55 + i * 0.12);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(now + i * 0.1);
      osc.stop(now + 0.8 + i * 0.12);
    });
    window.setTimeout(() => void ctx.close(), 1500);
  } catch {
    /* audio blocked until gesture — ignore */
  }
}

function notifyDone(phase: Phase) {
  const title = phase === "focus" ? "Pomodoro complete" : "Break over";
  const body =
    phase === "focus"
      ? "Time for a short break — or start the next tomato when ready."
      : "Ready for another focus tomato?";
  if ("Notification" in window && Notification.permission === "granted") {
    try {
      new Notification(title, { body, tag: "abhios-pomodoro" });
    } catch {
      /* ignore */
    }
  }
}

export function PomodoroPage() {
  const token = useAuth((s) => s.token);
  const [state, setState] = useState<PomodoroState>(() => loadState());
  const [now, setNow] = useState(() => Date.now());
  const completedRef = useRef(false);

  useEffect(() => {
    document.title = "Pomodoro · AbhiOS";
    return () => {
      document.title = "AbhiOS";
    };
  }, []);

  useEffect(() => {
    saveState(state);
  }, [state]);

  useEffect(() => {
    if (!state.running) return;
    const id = window.setInterval(() => setNow(Date.now()), 250);
    return () => window.clearInterval(id);
  }, [state.running]);

  const remainingMs = useMemo(() => {
    if (state.running && state.endsAt) return Math.max(0, state.endsAt - now);
    return state.remainingMs;
  }, [state.running, state.endsAt, state.remainingMs, now]);

  const durationMs = PHASE_MS[state.phase];
  const progress = 1 - remainingMs / durationMs;

  useEffect(() => {
    if (!state.running) {
      completedRef.current = false;
      return;
    }
    if (remainingMs > 0 || completedRef.current) return;
    completedRef.current = true;
    playTomatoRing();
    notifyDone(state.phase);

    setState((prev) => {
      if (prev.phase === "focus") {
        const nextSet = prev.setCount + 1;
        const longBreak = nextSet >= SET_SIZE;
        return {
          ...prev,
          running: false,
          endsAt: null,
          setCount: longBreak ? 0 : nextSet,
          totalCount: prev.totalCount + 1,
          phase: longBreak ? "longBreak" : "shortBreak",
          remainingMs: longBreak ? LONG_BREAK_MS : SHORT_BREAK_MS,
        };
      }
      return {
        ...prev,
        running: false,
        endsAt: null,
        phase: "focus",
        remainingMs: FOCUS_MS,
      };
    });
  }, [remainingMs, state.running, state.phase]);

  if (!token) return <Navigate to="/auth" replace />;

  function windAndStart() {
    if ("Notification" in window && Notification.permission === "default") {
      void Notification.requestPermission();
    }
    const startedAt = Date.now();
    // Keep the display clock in sync with endsAt so we never flash > 25:00.
    setNow(startedAt);
    setState((prev) => {
      const ms = prev.remainingMs > 0 ? prev.remainingMs : PHASE_MS[prev.phase];
      return {
        ...prev,
        running: true,
        endsAt: startedAt + ms,
        remainingMs: ms,
      };
    });
  }

  function pause() {
    setState((prev) => ({
      ...prev,
      running: false,
      endsAt: null,
      remainingMs: prev.endsAt ? Math.max(0, prev.endsAt - Date.now()) : prev.remainingMs,
    }));
  }

  function resetPhase() {
    setState((prev) => ({
      ...prev,
      running: false,
      endsAt: null,
      remainingMs: PHASE_MS[prev.phase],
    }));
  }

  function choosePhase(phase: Phase) {
    setState((prev) => ({
      ...prev,
      phase,
      running: false,
      endsAt: null,
      remainingMs: PHASE_MS[phase],
    }));
  }

  const dialRotation = progress * 360;

  return (
    <div className={`pomodoro-stage phase-${state.phase}`}>
      <header className="pomodoro-top">
        <div>
          <p className="pomodoro-kicker">Classic Pomodoro</p>
          <h1>Tomato timer</h1>
        </div>
        <p className="pomodoro-hint">Keep this window beside AbhiOS while you work.</p>
      </header>

      <div className="tomato-stage" aria-live="polite">
        <div className={`tomato ${state.running ? "is-ticking" : ""}`} role="img" aria-label="Pomodoro tomato timer">
          <div className="tomato-stem">
            <i className="leaf left" />
            <i className="leaf right" />
            <i className="stalk" />
          </div>
          <div className="tomato-body">
            <div className="tomato-shine" />
            <div className="tomato-dial">
              <div className="dial-face">
                <div className="dial-hand" style={{ transform: `rotate(${dialRotation}deg)` }} />
                <div className="dial-hub" />
                <span className="dial-time">{formatTime(remainingMs)}</span>
                <span className="dial-phase">{PHASE_LABEL[state.phase]}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="tomato-marks" aria-label={`${state.setCount} of ${SET_SIZE} tomatoes in this set`}>
        {Array.from({ length: SET_SIZE }).map((_, i) => (
          <span key={i} className={`mark${i < state.setCount ? " filled" : ""}`} title={`Tomato ${i + 1}`}>
            ●
          </span>
        ))}
        <span className="mark-total">{state.totalCount} done</span>
      </div>

      <div className="pomodoro-phases" role="tablist" aria-label="Timer mode">
        <button
          type="button"
          role="tab"
          aria-selected={state.phase === "focus"}
          className={state.phase === "focus" ? "active" : ""}
          onClick={() => choosePhase("focus")}
        >
          Focus 25
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={state.phase === "shortBreak"}
          className={state.phase === "shortBreak" ? "active" : ""}
          onClick={() => choosePhase("shortBreak")}
        >
          Break 5
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={state.phase === "longBreak"}
          className={state.phase === "longBreak" ? "active" : ""}
          onClick={() => choosePhase("longBreak")}
        >
          Long 15
        </button>
      </div>

      <div className="pomodoro-actions">
        {state.running ? (
          <button type="button" className="pomodoro-primary" onClick={pause}>
            Pause
          </button>
        ) : (
          <button type="button" className="pomodoro-primary" onClick={windAndStart}>
            {remainingMs < durationMs && remainingMs > 0 ? "Resume" : "Wind & start"}
          </button>
        )}
        <button type="button" className="pomodoro-secondary" onClick={resetPhase}>
          Reset
        </button>
      </div>

      <ol className="pomodoro-ritual">
        <li>Wind the tomato for one focus block.</li>
        <li>Work until it rings — then stop.</li>
        <li>Take the break it offers. After four, take a longer rest.</li>
      </ol>
    </div>
  );
}
