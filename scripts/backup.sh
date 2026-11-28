#!/usr/bin/env bash
# Backup AbhiOS local data (H2 DB + optional logs metadata).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DATA_DIR="${ROOT}/backend/data"
BACKUP_ROOT="${ABHIOS_BACKUP_DIR:-${ROOT}/.abhios/backups}"
STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
DEST="${BACKUP_ROOT}/abhios-${STAMP}"

mkdir -p "${DEST}"

if [[ ! -d "${DATA_DIR}" ]]; then
  echo "[abhios] No data directory at ${DATA_DIR} — nothing to back up."
  exit 0
fi

# Prefer stopping writes: warn if backend may be running.
if [[ -f "${ROOT}/.abhios/run/backend.pid" ]]; then
  echo "[abhios] WARNING: backend pid file present. Stop AbhiOS before backup for a consistent snapshot:"
  echo "         ${ROOT}/scripts/stop.sh"
fi

cp -a "${DATA_DIR}/." "${DEST}/data/"
printf '%s\n' "createdAt=${STAMP}" "source=${DATA_DIR}" > "${DEST}/MANIFEST.txt"
echo "[abhios] Backup written to ${DEST}"
echo "${DEST}"
