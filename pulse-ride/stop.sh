#!/bin/bash

# ── PulseRide — Stop All Services ────────────────────────────────────────────

ROOT="$(cd "$(dirname "$0")" && pwd)"
PIDS_DIR="$ROOT/pids"

GREEN='\033[0;32m'
RED='\033[0;31m'
CYAN='\033[0;36m'
NC='\033[0m'

log()  { echo -e "${CYAN}[PulseRide]${NC} $1"; }
ok()   { echo -e "${GREEN}✅ $1${NC}"; }
fail() { echo -e "${RED}⚠️  $1${NC}"; }

declare -a NAMES=(
  "pulse-ride-request-service"
  "pulse-ride-driver"
  "pulse-ride-match-service"
  "pulse-ride-lifecycle-service"
  "pulse-ride-notification-service"
)

declare -a PORTS=(9111 9112 9113 9114 8085)

log "Stopping all PulseRide services..."
echo ""

# Stop via PID files
for NAME in "${NAMES[@]}"; do
  PID_FILE="$PIDS_DIR/$NAME.pid"
  if [[ -f "$PID_FILE" ]]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
      kill "$PID"
      ok "Stopped $NAME (PID: $PID)"
    else
      fail "$NAME was not running (PID: $PID)"
    fi
    rm -f "$PID_FILE"
  else
    fail "No PID file for $NAME"
  fi
done

# Double check — kill anything still on the ports
echo ""
log "Cleaning up ports..."
for PORT in "${PORTS[@]}"; do
  PID=$(lsof -ti tcp:$PORT 2>/dev/null || true)
  if [[ -n "$PID" ]]; then
    kill -9 $PID 2>/dev/null || true
    ok "Freed port $PORT"
  fi
done

echo ""
ok "All services stopped."
