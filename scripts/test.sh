#!/usr/bin/env bash
# Unit tests for the pure-Java logic (no Android needed).
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAVA_HOME="${JAVA_HOME:-/workspace/jdk}"
JUNIT_JAR="${JUNIT_JAR:-/tmp/junit-console.jar}"
OUT="$ROOT/build/test-classes"
rm -rf "$OUT"
mkdir -p "$OUT"
find "$ROOT/app/src/main/java/com/a2/canteen/core" "$ROOT/app/src/test/java" -name '*.java' > "$ROOT/build/test-sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -d "$OUT" -cp "$JUNIT_JAR" @"$ROOT/build/test-sources.txt"
"$JAVA_HOME/bin/java" -jar "$JUNIT_JAR" execute -cp "$OUT" --scan-classpath --disable-banner --details=summary
