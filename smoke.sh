#!/usr/bin/env bash
# Runs the in-client smoke test and prints its verdict. Usage: ./smoke.sh
# Screenshots end up in build/smoke-run/screenshots.
cd "$(dirname "$0")" || exit 2
RUN=build/smoke-run
rm -rf "$RUN/screenshots" "$RUN/pulse" "$RUN/saves/smoke" "$RUN/smoke-result.txt" "$RUN/crash-reports"
mkdir -p "$RUN"
[ -f "$RUN/options.txt" ] || printf 'guiScale:2\nsoundCategory_master:0.0\nrenderDistance:4\n' > "$RUN/options.txt"
timeout "${SMOKE_TIMEOUT:-170}" ./gradlew playClient -Ppulse.smoke=true --offline --console=plain > build/smoke.log 2>&1
if [ ! -f "$RUN/smoke-result.txt" ]; then
  echo "NO RESULT - client crashed or hung"
  grep -nE 'Exception|Error|Caused by|error:' build/smoke.log | tail -30
  exit 1
fi
cat "$RUN/smoke-result.txt"; echo
grep -nE 'Pulse/.*(ERROR|WARN)|InvalidInjection|MixinApply' build/smoke.log | head
grep -q '^PASS' "$RUN/smoke-result.txt"
