/** Open (or focus) the companion Pomodoro tomato in its own window. */
export function openPomodoroWindow() {
  const url = `${window.location.origin}/pomodoro`;
  const features = [
    "popup=yes",
    "width=420",
    "height=720",
    "left=80",
    "top=80",
    "resizable=yes",
    "scrollbars=yes",
  ].join(",");

  const existing = window.open("", "abhios-pomodoro", features);
  if (existing) {
    try {
      if (existing.location.href === "about:blank" || !existing.location.pathname.includes("/pomodoro")) {
        existing.location.href = url;
      }
      existing.focus();
      return existing;
    } catch {
      // Cross-origin or closed — open fresh
    }
  }
  return window.open(url, "abhios-pomodoro", features);
}
