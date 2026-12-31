#!/usr/bin/env bash
# The in-client test of ../fabric for the newest Minecraft; same arguments.
cd "$(dirname "$0")" || exit 2
[ -n "$JAVA_HOME" ] || export JAVA_HOME=$(cygpath -w ~/.jdks/jdk-25*)
jar=~/.gradle/caches/fabric-loom/$(sed -n 's/^minecraft=//p' gradle.properties)/minecraft-client.jar
SMOKE_HOME=$PWD SMOKE_DATA_VERSION=$(unzip -p "$jar" version.json | grep -oE '"world_version": *[0-9]+' | grep -oE '[0-9]+$') exec ../fabric/smoke.sh "$@"
