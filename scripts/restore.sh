#!/usr/bin/env bash
# Restore AbhiOS local H2 data from a backup directory created by backup.sh.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DATA_DIR="${ROOT}/backend/data"

if [[ $# -lt 1 ]]; then
  echo "Usage: scripts/restore.sh <backup-dir>" >&2
  echo "Example: scripts/restore.sh .abhios/backups/abhios-20261128T120000Z" >&2
  exit 1
fi

SRC="$1"
if [[ ! -d "${SRC}/data" ]]; then
  echo "[abhios] ERROR: ${SRC}/data not found (expected backup layout)." >&2
  exit 1
fi

if [[ -f "${ROOT}/.abhios/run/backend.pid" ]]; then
  echo "[abhios] ERROR: stop AbhiOS before restore: scripts/stop.sh" >&2
  exit 1
fi

mkdir -p "${DATA_DIR}"
# Safety copy of current data
SAFETY="${ROOT}/.abhios/backups/pre-restore-$(date -u +%Y%m%dT%H%M%SZ)"
mkdir -p "${SAFETY}"
if compgen -G "${DATA_DIR}/*" > /dev/null; then
  cp -a "${DATA_DIR}/." "${SAFETY}/data/"
  echo "[abhios] Current data copied to ${SAFETY}"
fi

rm -rf "${DATA_DIR:?}/"*
cp -a "${SRC}/data/." "${DATA_DIR}/"
echo "[abhios] Restored from ${SRC} into ${DATA_DIR}"
echo "[abhios] Start AbhiOS with scripts/start.sh"
