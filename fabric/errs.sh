#!/usr/bin/env bash
# Compiles and prints one line per error: place, message, source line.
export JAVA_HOME=$(cygpath -w ~/.jdks/jdk-21.0.13.1+2)
./gradlew compileJava --offline --console=plain -q > build.log 2>&1
echo "errors: $(grep -c 'error:' build.log)"
grep "went wrong" -A2 build.log | tail -2
grep "error:" -A1 build.log | grep -v "^--" | sed -E 's#^.*pulse[\\/]client[\\/]##; s/^ +//' | paste - - | sort -u | cut -c1-${2:-210} | head -${1:-120}
