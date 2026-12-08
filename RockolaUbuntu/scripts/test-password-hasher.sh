#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT
javac -d "$TMP_DIR" \
  src/main/java/com/rockola/security/PasswordHasher.java \
  src/test/java/com/rockola/security/PasswordHasherSelfTest.java
java -cp "$TMP_DIR" com.rockola.security.PasswordHasherSelfTest
