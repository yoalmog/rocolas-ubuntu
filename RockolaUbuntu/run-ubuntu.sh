#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

EXTRA_OPTS=""
if [ -n "${WAYLAND_DISPLAY:-}" ]; then
  export DISPLAY=:0
  EXTRA_OPTS="-Dprism.order=sw"
fi

mvn javafx:run ${EXTRA_OPTS}
