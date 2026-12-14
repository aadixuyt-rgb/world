#!/usr/bin/env sh
set -eu
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle 8.12 was not found. Install Gradle and add it to PATH." >&2
  exit 1
fi
gradle build
echo "Built mod: build/libs/WorldFX-1.0.0.jar"
