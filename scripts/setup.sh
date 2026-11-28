#!/usr/bin/env bash
# One-time / refresh setup for AbhiOS local development.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

log() { printf '[abhios] %s\n' "$*"; }
die() { printf '[abhios] ERROR: %s\n' "$*" >&2; exit 1; }

command -v java >/dev/null 2>&1 || die "Java not found (need 21+)"
command -v npm >/dev/null 2>&1 || die "npm not found (need Node 22+)"

major="$(java -version 2>&1 | head -n1 | sed -n 's/.*"\([0-9]*\).*/\1/p')"
if [[ -z "${major}" || "${major}" -lt 21 ]]; then
  die "Java 21+ required (found: ${major:-unknown})"
fi

mkdir -p "${ROOT}/backend/data" "${ROOT}/.abhios/logs" "${ROOT}/.abhios/run"

log "Building backend (tests + bootJar)…"
(
  cd "${ROOT}/backend"
  ./gradlew test bootJar --no-daemon
)

log "Installing frontend dependencies…"
(
  cd "${ROOT}/frontend"
  npm install
  npm run build
)

log "Setup complete. Start with: scripts/start.sh"
