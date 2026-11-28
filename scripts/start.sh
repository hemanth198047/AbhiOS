#!/usr/bin/env bash
# Build + start AbhiOS. Prompt returns in this same terminal so you can run stop.sh here.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RUN_DIR="${ROOT}/.abhios/run"
LOG_DIR="${ROOT}/.abhios/logs"
BACKEND_PID_FILE="${RUN_DIR}/backend.pid"
FRONTEND_PID_FILE="${RUN_DIR}/frontend.pid"
BACKEND_LOG="${LOG_DIR}/backend.log"
FRONTEND_LOG="${LOG_DIR}/frontend.log"

USE_POSTGRES=0
SKIP_INSTALL=0
SKIP_BUILD=0
DO_WAIT=0
STAY=0
WAIT_SECONDS=90

usage() {
  cat <<'EOF'
Usage: scripts/start.sh [options]

Builds and starts AbhiOS (no separate setup step). Returns this terminal's
prompt so you can stop with: scripts/stop.sh

Options:
  --postgres      Start Postgres via docker compose
  --skip-install  Skip npm install
  --skip-build    Skip backend bootJar
  --wait          Wait until healthy before returning the prompt
  --wait-sec <n>  Health timeout seconds (default: 90)
  --stay          Wait for Enter in this terminal, then stop
  -h, --help      Show help
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --postgres) USE_POSTGRES=1; shift ;;
    --skip-install) SKIP_INSTALL=1; shift ;;
    --skip-build) SKIP_BUILD=1; shift ;;
    --wait) DO_WAIT=1; shift ;;
    --stay) STAY=1; shift ;;
    --wait-sec)
      WAIT_SECONDS="${2:?--wait-sec requires a number}"
      shift 2
      ;;
    -h|--help) usage; exit 0 ;;
    *)
      echo "Unknown option: $1" >&2
      usage >&2
      exit 1
      ;;
  esac
done

mkdir -p "${RUN_DIR}" "${LOG_DIR}" "${ROOT}/backend/data"

log() { printf '[abhios] %s\n' "$*"; }
die() { printf '[abhios] ERROR: %s\n' "$*" >&2; exit 1; }

require_cmd() {
  command -v "$1" >/dev/null 2>&1 || die "Required command not found: $1"
}

java_major() {
  local ver
  ver="$(java -version 2>&1 | head -n1)"
  if [[ "${ver}" =~ \"([0-9]+) ]]; then
    echo "${BASH_REMATCH[1]}"
  else
    echo 0
  fi
}

is_running_pid() {
  local pid_file="$1"
  [[ -f "${pid_file}" ]] || return 1
  local pid
  pid="$(cat "${pid_file}")"
  [[ -n "${pid}" ]] && kill -0 "${pid}" 2>/dev/null
}

wait_http() {
  local url="$1"
  local label="$2"
  local deadline=$((SECONDS + WAIT_SECONDS))
  log "Waiting for ${label} (up to ${WAIT_SECONDS}s)..."
  while (( SECONDS < deadline )); do
    if curl -fsS --max-time 2 "${url}" >/dev/null 2>&1; then
      log "${label} is up (${url})"
      return 0
    fi
    sleep 1
  done
  die "${label} did not become ready within ${WAIT_SECONDS}s - see logs in ${LOG_DIR}"
}

require_cmd java
require_cmd curl
require_cmd npm

major="$(java_major)"
if (( major < 21 )); then
  die "Java 21+ required (found major version ${major})"
fi

if [[ ! -x "${ROOT}/backend/gradlew" ]]; then
  die "Missing executable backend/gradlew"
fi

if (( SKIP_BUILD == 0 )); then
  log "Building backend (bootJar)..."
  (cd "${ROOT}/backend" && ./gradlew bootJar --no-daemon)
else
  log "Skipping backend bootJar (--skip-build)"
fi

if (( SKIP_INSTALL == 0 )); then
  log "Installing/refreshing frontend dependencies (npm install)..."
  (cd "${ROOT}/frontend" && npm install)
fi

if (( USE_POSTGRES == 1 )); then
  require_cmd docker
  if ! docker compose version >/dev/null 2>&1 && ! docker-compose version >/dev/null 2>&1; then
    die "Docker Compose is required for --postgres"
  fi
  log "Starting Postgres (docker compose)..."
  (
    cd "${ROOT}"
    if docker compose version >/dev/null 2>&1; then
      docker compose up -d db
    else
      docker-compose up -d db
    fi
  )
  log "Waiting for Postgres on localhost:5432..."
  deadline=$((SECONDS + WAIT_SECONDS))
  until (echo >/dev/tcp/127.0.0.1/5432) >/dev/null 2>&1; do
    if (( SECONDS >= deadline )); then
      die "Postgres did not open port 5432 in time"
    fi
    sleep 1
  done
  sleep 2
  export SPRING_PROFILES_ACTIVE=postgres
  log "Backend will use profile: postgres"
else
  unset SPRING_PROFILES_ACTIVE || true
  log "Using default H2 database (backend/data)"
fi

if is_running_pid "${BACKEND_PID_FILE}"; then
  log "Backend already running (pid $(cat "${BACKEND_PID_FILE}"))"
else
  log "Starting backend on :8080..."
  (
    cd "${ROOT}/backend"
    if command -v setsid >/dev/null 2>&1; then
      setsid ./gradlew bootRun --no-daemon >"${BACKEND_LOG}" 2>&1 &
    else
      nohup ./gradlew bootRun --no-daemon >"${BACKEND_LOG}" 2>&1 &
    fi
    echo $! >"${BACKEND_PID_FILE}"
  )
fi

if is_running_pid "${FRONTEND_PID_FILE}"; then
  log "Frontend already running (pid $(cat "${FRONTEND_PID_FILE}"))"
else
  log "Starting frontend on :5173..."
  (
    cd "${ROOT}/frontend"
    if command -v setsid >/dev/null 2>&1; then
      setsid npm run dev -- --host 127.0.0.1 --port 5173 >"${FRONTEND_LOG}" 2>&1 &
    else
      nohup npm run dev -- --host 127.0.0.1 --port 5173 >"${FRONTEND_LOG}" 2>&1 &
    fi
    echo $! >"${FRONTEND_PID_FILE}"
  )
fi

if (( DO_WAIT == 1 )); then
  wait_http "http://127.0.0.1:8080/actuator/health" "Backend"
  wait_http "http://127.0.0.1:5173" "Frontend"
else
  log "Apps are starting in the background (prompt is free now)."
  log "Give them ~20-40s, then open http://localhost:5173"
fi

cat <<EOF

AbhiOS launched.

  App       http://localhost:5173
  API       http://localhost:8080
  Pomodoro  http://localhost:5173/pomodoro
  Logs      ${LOG_DIR}/

Stop in THIS same terminal:
  ${ROOT}/scripts/stop.sh
EOF

if (( STAY == 1 )); then
  echo ""
  echo "Press Enter to STOP AbhiOS (Ctrl+C leaves apps running)."
  if ! read -r _; then
    log "Interrupted - apps left running."
    exit 0
  fi
  log "Stopping from this same terminal..."
  if (( USE_POSTGRES == 1 )); then
    "${ROOT}/scripts/stop.sh" --postgres
  else
    "${ROOT}/scripts/stop.sh"
  fi
fi
