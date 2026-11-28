#!/usr/bin/env bash
# Start AbhiOS: dependency checks, optional Postgres, backend (8080), frontend (5173).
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
WAIT_SECONDS=90

usage() {
  cat <<'EOF'
Usage: scripts/start.sh [options]

Starts AbhiOS backend + frontend for local development.

Options:
  --postgres      Start Postgres via docker compose and run backend with
                  SPRING_PROFILES_ACTIVE=postgres (requires Docker)
  --skip-install  Do not run npm install even if node_modules is missing
  --wait <sec>    Seconds to wait for services to become healthy (default: 90)
  -h, --help      Show this help

Default DB is H2 (file under backend/data) — no Docker required.

URLs:
  App      http://localhost:5173
  API      http://localhost:8080
  Health   http://localhost:8080/actuator/health

Stop with: scripts/stop.sh
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --postgres) USE_POSTGRES=1; shift ;;
    --skip-install) SKIP_INSTALL=1; shift ;;
    --wait)
      WAIT_SECONDS="${2:?--wait requires a number}"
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
  while (( SECONDS < deadline )); do
    if curl -fsS --max-time 2 "${url}" >/dev/null 2>&1; then
      log "${label} is up (${url})"
      return 0
    fi
    sleep 1
  done
  die "${label} did not become ready within ${WAIT_SECONDS}s — see logs in ${LOG_DIR}"
}

# —— Prerequisites ——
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

# —— Optional Postgres ——
if (( USE_POSTGRES == 1 )); then
  require_cmd docker
  if ! docker compose version >/dev/null 2>&1 && ! docker-compose version >/dev/null 2>&1; then
    die "Docker Compose is required for --postgres"
  fi
  log "Starting Postgres (docker compose)…"
  (
    cd "${ROOT}"
    if docker compose version >/dev/null 2>&1; then
      docker compose up -d db
    else
      docker-compose up -d db
    fi
  )
  log "Waiting for Postgres on localhost:5432…"
  deadline=$((SECONDS + WAIT_SECONDS))
  until (echo >/dev/tcp/127.0.0.1/5432) >/dev/null 2>&1; do
    if (( SECONDS >= deadline )); then
      die "Postgres did not open port 5432 in time"
    fi
    sleep 1
  done
  # Give Postgres a moment after the port opens
  sleep 2
  export SPRING_PROFILES_ACTIVE=postgres
  log "Backend will use profile: postgres"
else
  unset SPRING_PROFILES_ACTIVE || true
  log "Using default H2 database (backend/data)"
fi

# —— Frontend deps ——
if (( SKIP_INSTALL == 0 )); then
  if [[ ! -d "${ROOT}/frontend/node_modules" ]]; then
    log "Installing frontend dependencies (npm install)…"
    (cd "${ROOT}/frontend" && npm install)
  else
    log "Frontend node_modules present — skipping npm install (use a fresh install manually if needed)"
  fi
fi

# —— Avoid duplicate starts ——
if is_running_pid "${BACKEND_PID_FILE}"; then
  log "Backend already running (pid $(cat "${BACKEND_PID_FILE}"))"
else
  log "Starting backend on :8080…"
  (
    cd "${ROOT}/backend"
    # New session so stop.sh can terminate the whole Gradle/Java tree
    # Prefer bootRun for local/dev; inherits SPRING_PROFILES_ACTIVE when set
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
  log "Starting frontend on :5173…"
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

wait_http "http://127.0.0.1:8080/actuator/health" "Backend"
wait_http "http://127.0.0.1:5173" "Frontend"

cat <<EOF

AbhiOS is running.

  App       http://localhost:5173
  API       http://localhost:8080
  Health    http://localhost:8080/actuator/health

  Logs      ${LOG_DIR}/
  PIDs      ${RUN_DIR}/

Stop with:  ${ROOT}/scripts/stop.sh
EOF
