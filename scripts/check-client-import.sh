#!/usr/bin/env bash
set -euo pipefail

CLIENT_DIR="client/sa-mp-mobile"
EXPECTED_COMMIT="3bb3b7636a426daba684c3fd3cde9d1faf60e7de"

test -f .gitmodules
grep -Fq "https://github.com/blazervng/gta-2.10.git" .gitmodules

test -f "$CLIENT_DIR/LICENSE"
grep -Fq "Copyright (c) 2025 kuzia15" "$CLIENT_DIR/LICENSE"
test -f "$CLIENT_DIR/app/build.gradle"
test -f "$CLIENT_DIR/app/src/main/AndroidManifest.xml"
test -f "$CLIENT_DIR/app/src/main/cpp/CMakeLists.txt"

ACTUAL_COMMIT="$(git -C "$CLIENT_DIR" rev-parse HEAD)"
if [[ "$ACTUAL_COMMIT" != "$EXPECTED_COMMIT" ]]; then
  echo "Unexpected upstream client revision: $ACTUAL_COMMIT"
  exit 1
fi

# Never import the upstream private signing material/config into LifeRush.
test ! -e app/src/main/key.jks
if grep -Eq 'storePassword|keyPassword|storeFile' app/build.gradle; then
  echo "LifeRush app module must not contain embedded signing credentials."
  exit 1
fi

echo "Client source pin, license, native project markers and signing boundary: OK"
