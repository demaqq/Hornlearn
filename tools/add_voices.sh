#!/bin/sh
# Bundles recordings from the voice studio into the app, for every learner.
# Usage: tools/add_voices.sh hornlearn-voices-tigrinya.zip [more.zip ...]
set -e
assets="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/assets"
mkdir -p "$assets"
for zip in "$@"; do
  # Only voices/<language>/<word id>.m4a is taken from the archive.
  unzip -o -q "$zip" 'voices/*/*.m4a' -d "$assets"
done
for d in "$assets"/voices/*/; do echo "$(basename "$d"): $(ls "$d" | wc -l) clips"; done
