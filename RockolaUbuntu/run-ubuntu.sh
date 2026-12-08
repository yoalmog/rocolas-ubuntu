#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [ -n "${WAYLAND_DISPLAY:-}" ]; then
  export DISPLAY=:0
  export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -Dprism.order=sw"
fi

mvn javafx:run
