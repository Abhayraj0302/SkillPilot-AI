#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."
source .venv/bin/activate

LAN_IP="$(ipconfig getifaddr en0 2>/dev/null || true)"
if [[ -z "$LAN_IP" ]]; then
    LAN_IP="$(ipconfig getifaddr en1 2>/dev/null || true)"
fi

if [[ -n "$LAN_IP" ]]; then
    printf 'API reachable from phone at http://%s:8001/api/v1/\n' "$LAN_IP"
else
    printf 'Phone URL unavailable: no LAN IPv4 address found on en0 or en1.\n' >&2
fi

exec uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload