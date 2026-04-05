#!/bin/bash

# ── PulseRide — Start All Services ───────────────────────────────────────────
# Usage:
#   ./start.sh          → build + start all services
#   ./start.sh --no-build → skip build, just start jars
#   ./stop.sh           → stop all services

set -e

ROOT="$(cd "$(dirname "$0")" && pwd)"
LOGS_DIR="$ROOT/logs"
PIDS_DIR="$ROOT/pids"

mkdir -p "$LOGS_DIR" "$PIDS_DIR"

GREEN='\033[0;32m'
AMBER='\033[0;33m'
RED='\033[0;31m'
CYAN='\033[0;36m'
NC='\033[0m'

log()  { echo -e "${CYAN}[PulseRide]${NC} $1"; }
ok()   { echo -e "${GREEN}✅ $1${NC}"; }
warn() { echo -e "${AMBER}⚠️  $1${NC}"; }
fail() { echo -e "${RED}❌ $1${NC}"; exit 1; }

# ── Services config ───────────────────────────────────────────────────────────
declare -a NAMES=(
  "pulse-ride-request-service"
  "pulse-ride-driver"
  "pulse-ride-match-service"
  "pulse-ride-lifecycle-service"
  "pulse-ride-notification-service"
)

declare -a PORTS=(9111 9112 9113 9114 8085)

declare -a JARS=(
  "pulse-ride-request-service/target/pulse-ride-request-service-0.0.1-SNAPSHOT.jar"
  "pulse-ride-driver/target/pulse-ride-driver-0.0.1-SNAPSHOT.jar"
  "pulse-ride-match-service/target/pulse-ride-match-service-0.0.1-SNAPSHOT.jar"
  "pulse-ride-lifecycle-service/target/pulse-ride-lifecycle-service-0.0.1-SNAPSHOT.jar"
  "pulse-ride-notification-service/target/pulse-ride-notification-service-0.0.1-SNAPSHOT.jar"
)

# ── Build ─────────────────────────────────────────────────────────────────────
if [[ "$1" != "--no-build" ]]; then
  log "Building all modules..."
  cd "$ROOT"
  mvn clean install -DskipTests -q || fail "Maven build failed"
  ok "Build complete"
else
  warn "Skipping build (--no-build)"
fi

# ── Kill anything already on our ports ───────────────────────────────────────
log "Checking ports..."
for PORT in "${PORTS[@]}"; do
  PID=$(lsof -ti tcp:$PORT 2>/dev/null || true)
  if [[ -n "$PID" ]]; then
    warn "Port $PORT in use by PID $PID — killing it"
    kill -9 $PID 2>/dev/null || true
    sleep 1
  fi
done

# ── Start each service ────────────────────────────────────────────────────────
cd "$ROOT"

for i in "${!NAMES[@]}"; do
  NAME="${NAMES[$i]}"
  JAR="${JARS[$i]}"
  PORT="${PORTS[$i]}"
  LOG="$LOGS_DIR/$NAME.log"
  PID_FILE="$PIDS_DIR/$NAME.pid"

  if [[ ! -f "$JAR" ]]; then
    fail "JAR not found: $JAR — run without --no-build"
  fi

  log "Starting $NAME on port $PORT..."

  nohup java -jar "$JAR" \
    --server.port=$PORT \
    > "$LOG" 2>&1 &

  echo $! > "$PID_FILE"
  ok "$NAME started (PID: $!, log: logs/$NAME.log)"

  # Small delay so services start in order
  sleep 2
done

# ── Wait for all services to be healthy ───────────────────────────────────────
echo ""
log "Waiting for services to be ready..."
sleep 5

ALL_UP=true
for i in "${!NAMES[@]}"; do
  NAME="${NAMES[$i]}"
  PORT="${PORTS[$i]}"
  HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:$PORT/actuator/health" 2>/dev/null || echo "000")
  if [[ "$HTTP_CODE" == "200" ]]; then
    ok "$NAME → http://localhost:$PORT ✓"
  else
    warn "$NAME → http://localhost:$PORT (still starting, check logs/$NAME.log)"
    ALL_UP=false
  fi
done

echo ""
if $ALL_UP; then
  ok "All services are up!"
else
  warn "Some services are still starting. Give them 10-15 seconds."
  warn "Check logs with: tail -f logs/<service-name>.log"
fi

echo ""
echo -e "${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${CYAN} PulseRide Services${NC}"
echo -e "${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e " Request service    → ${GREEN}http://localhost:9111${NC}"
echo -e " Driver simulator   → ${GREEN}http://localhost:9112${NC}"
echo -e " Match service      → ${GREEN}http://localhost:9113${NC}"
echo -e " Lifecycle service  → ${GREEN}http://localhost:9114${NC}"
echo -e " Notification (SSE) → ${GREEN}http://localhost:8085${NC}"
echo -e "${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
echo -e " Stop all:  ${AMBER}./stop.sh${NC}"
echo -e " View logs: ${AMBER}tail -f logs/<service>.log${NC}"
echo ""
