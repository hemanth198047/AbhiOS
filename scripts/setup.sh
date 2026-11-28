#!/usr/bin/env bash
# Deprecated - setup is folded into start.sh
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
echo "[abhios] setup.sh is no longer needed - start.sh builds and runs."
echo "[abhios] Forwarding to start.sh ..."
exec "${ROOT}/start.sh" "$@"
