#!/usr/bin/env bash
# Stop AbhiOS processes started by scripts/start.sh
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RUN_DIR="${ROOT}/.abhios/run"
BACKEND_PID_FILE="${RUN_DIR}/backend.pid"
FRONTEND_PID_FILE="${RUN_DIR}/frontend.pid"
STOP_POSTGRES=0

usage() {
  cat <<'EOF'
Usage: scripts/stop.sh [--postgres]

Stops AbhiOS backend/frontend started via scripts/start.sh.
With --postgres, also runs: docker compose stop db
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --postgres) STOP_POSTGRES=1; shift ;;
    -h|--help) usage; exit 0 ;;
    *)
      echo "Unknown option: $1" >&2
      usage >&2
      exit 1
      ;;
  esac
done

log() { printf '[abhios] %s\n' "$*"; }

stop_tree() {
  local label="$1"
  local pid_file="$2"
  if [[ ! -f "${pid_file}" ]]; then
    log "${label}: no pid file"
    return 0
  fi
  local pid
  pid="$(cat "${pid_file}" 2>/dev/null || true)"
  if [[ -z "${pid}" ]]; then
    rm -f "${pid_file}"
    log "${label}: empty pid file removed"
    return 0
  fi
  if ! kill -0 "${pid}" 2>/dev/null; then
    rm -f "${pid_file}"
    log "${label}: not running (stale pid ${pid})"
    return 0
  fi

  # Kill process group when possible (gradlew / npm spawn children)
  local pgid
  pgid="$(ps -o pgid= -p "${pid}" 2>/dev/null | tr -d ' ' || true)"
  if [[ -n "${pgid}" && "${pgid}" != "0" && "${pgid}" != "1" ]]; then
    kill -TERM "-${pgid}" 2>/dev/null || kill -TERM "${pid}" 2>/dev/null || true
  else
    kill -TERM "${pid}" 2>/dev/null || true
  fi

  local i
  for i in $(seq 1 20); do
    if ! kill -0 "${pid}" 2>/dev/null; then
      break
    fi
    sleep 0.25
  done
  if kill -0 "${pid}" 2>/dev/null; then
    if [[ -n "${pgid}" && "${pgid}" != "0" && "${pgid}" != "1" ]]; then
      kill -KILL "-${pgid}" 2>/dev/null || kill -KILL "${pid}" 2>/dev/null || true
    else
      kill -KILL "${pid}" 2>/dev/null || true
    fi
  fi
  rm -f "${pid_file}"
  log "${label}: stopped (was pid ${pid})"
}

# Also clear common listeners if pid tracking missed a child
free_port() {
  local port="$1"
  if command -v lsof >/dev/null 2>&1; then
    local pids
    pids="$(lsof -tiTCP:"${port}" -sTCP:LISTEN 2>/dev/null || true)"
    if [[ -n "${pids}" ]]; then
      # shellcheck disable=SC2086
      kill -TERM ${pids} 2>/dev/null || true
      sleep 0.5
      # shellcheck disable=SC2086
      kill -KILL ${pids} 2>/dev/null || true
      log "Cleared listeners on port ${port}"
    fi
  fi
}

stop_tree "backend" "${BACKEND_PID_FILE}"
stop_tree "frontend" "${FRONTEND_PID_FILE}"
free_port 8080
free_port 5173

if (( STOP_POSTGRES == 1 )); then
  if command -v docker >/dev/null 2>&1; then
    (
      cd "${ROOT}"
      if docker compose version >/dev/null 2>&1; then
        docker compose stop db || true
      elif docker-compose version >/dev/null 2>&1; then
        docker-compose stop db || true
      fi
    )
    log "Postgres compose service stop requested"
  else
    log "Docker not available — skipped --postgres stop"
  fi
fi

log "Done."
