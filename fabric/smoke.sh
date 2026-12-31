#!/usr/bin/env bash
# Runs the in-client test. Usage: smoke.sh [hud] [world] [fight] [speed] [host]; without arguments the first three, two at a time.
# Results and screenshots end up in build/smoke/<part>.
cd "${SMOKE_HOME:-$(dirname "$0")}" || exit 2
[ -n "$JAVA_HOME" ] || export JAVA_HOME=$(cygpath -w ~/.jdks/jdk-21*)
[ $# -gt 0 ] || set -- hud world fight
./gradlew smokeCommand --offline --console=plain -q > build/smoke-build.log 2>&1 || { tail -30 build/smoke-build.log; exit 1; }

run() {
  local dir=build/smoke/$1
  rm -rf "$dir"
  mkdir -p "$dir"
  printf 'version:'"${SMOKE_DATA_VERSION:-4671}"'\nguiScale:2\nsoundCategory_master:0.0\nrenderDistance:4\nonboardAccessibility:false\nskipMultiplayerWarning:true\ntutorialStep:none\nmaxFps:260\nenableVsync:false\n' > "$dir/options.txt"
  (cd "$dir" && timeout "${SMOKE_TIMEOUT:-240}" "$JAVA_HOME/bin/java" "-Dpulse.smoke=$1" -Xmx1500m @../../smoke.args > client.log 2>&1)
  if [ -f "$dir/smoke-result.txt" ]; then
    echo "$(cat "$dir/smoke-result.txt")"
  else
    echo "NO RESULT for $1 - client crashed or hung"
    grep -nE 'Exception|Error|Caused by' -A2 "$dir/client.log" | head -40
  fi
  grep -nE 'Pulse/.*(ERROR|WARN)|InvalidInjection|MixinApply|Exception' "$dir/client.log" | grep -v SignedJWT | head -20
  grep -q '^PASS' "$dir/smoke-result.txt" 2>/dev/null
}
export -f run
printf '%s\n' "$@" | xargs -P "${SMOKE_JOBS:-2}" -I{} bash -c 'run {}'
