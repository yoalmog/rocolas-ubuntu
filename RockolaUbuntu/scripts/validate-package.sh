#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash -n install-ubuntu.sh run-ubuntu.sh scripts/test-password-hasher.sh
python3 - <<'PY'
import xml.etree.ElementTree as ET
ET.parse('pom.xml')
print('pom.xml: valid XML')
PY
./scripts/test-password-hasher.sh
printf 'Static package checks: PASS\n'
