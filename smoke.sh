#!/usr/bin/env bash
# Runs the in-client smoke test and prints its verdict.
#   ./smoke.sh           development classes
#   ./smoke.sh release   the shipped JAR on real, obfuscated Forge
# Set PULSE_JAVA to run on another java.exe, see build.gradle.kts.
# PULSE_MODS="a.jar;b.jar" adds other mods to the release run.
# Screenshots end up in build/{smoke-run,release-smoke-run}/screenshots.
cd "$(dirname "$0")" || exit 2
TASK=playClient RUN=build/smoke-run LOG=build/smoke.log
[ "$1" = release ] && TASK=playRelease RUN=build/release-smoke-run LOG=build/release-smoke.log
mkdir -p "$RUN"
rm -rf "$RUN/screenshots" "$RUN/pulse" "$RUN/saves/smoke" "$RUN/smoke-result.txt" "$RUN/smoke-performance.txt" "$RUN/crash-reports"
[ -f "$RUN/options.txt" ] || printf 'guiScale:2\nsoundCategory_master:0.0\nrenderDistance:4\n' > "$RUN/options.txt"
timeout "${SMOKE_TIMEOUT:-300}" ./gradlew "$TASK" -Ppulse.smoke=true ${PULSE_JAVA:+"-Ppulse.java=$PULSE_JAVA"} ${PULSE_MODS:+"-Ppulse.mods=$PULSE_MODS"} --offline --console=plain > "$LOG" 2>&1
if [ ! -f "$RUN/smoke-result.txt" ]; then
  echo "NO RESULT - client crashed or hung"
  grep -nE 'Exception|Error|Caused by|error:|What went wrong' -A1 "$LOG" | tail -40
  exit 1
fi
cat "$RUN/smoke-result.txt"; echo
cat "$RUN/smoke-performance.txt"
grep -nE 'Pulse/.*(ERROR|WARN)|InvalidInjection|MixinApply|Exception' "$LOG" | head -20
grep -q '^PASS' "$RUN/smoke-result.txt"
