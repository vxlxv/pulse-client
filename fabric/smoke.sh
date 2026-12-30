#!/usr/bin/env bash
# Runs the in-client test and prints its verdict. Screenshots end up in build/smoke-run/screenshots.
cd "$(dirname "$0")" || exit 2
[ -n "$JAVA_HOME" ] || export JAVA_HOME=$(cygpath -w ~/.jdks/jdk-21*)
RUN=build/smoke-run LOG=build/smoke.log
mkdir -p "$RUN"
rm -rf "$RUN/screenshots" "$RUN/pulse" "$RUN/saves/smoke" "$RUN/smoke-result.txt" "$RUN/crash-reports"
printf 'version:4671\nguiScale:2\nsoundCategory_master:0.0\nrenderDistance:4\nonboardAccessibility:false\nskipMultiplayerWarning:true\ntutorialStep:none\nmaxFps:260\nenableVsync:false\n' > "$RUN/options.txt"
timeout "${SMOKE_TIMEOUT:-300}" ./gradlew runSmoke --offline --console=plain > "$LOG" 2>&1
if [ ! -f "$RUN/smoke-result.txt" ]; then
  echo "NO RESULT - client crashed or hung"
  grep -nE 'Exception|Error|Caused by|error:|went wrong' -A2 "$LOG" | head -60
  exit 1
fi
cat "$RUN/smoke-result.txt"; echo
grep -nE 'Pulse/.*(ERROR|WARN)|InvalidInjection|MixinApply|Exception' "$LOG" | head -20
grep -q '^PASS' "$RUN/smoke-result.txt"
