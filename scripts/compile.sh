#!/usr/bin/env bash
# Compiles the app and produces an unsigned, aligned APK (no signing).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAVA_HOME="${JAVA_HOME:-/workspace/jdk}"
SDK="${ANDROID_SDK_ROOT:-/tmp/asdk}"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-34/android.jar"
OUT="$ROOT/build"

INFO="$ROOT/app/src/main/java/com/a2/canteen/BuildInfo.java"
VERSION_NAME="$(sed -n 's/.*VERSION_NAME = "\([^"]*\)".*/\1/p' "$INFO")"
VERSION_CODE="$(sed -n 's/.*VERSION_CODE = \([0-9]*\).*/\1/p' "$INFO")"

mkdir -p "$ROOT/app/src/main/assets"
rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

"$BT/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$PLATFORM" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
  -R "$OUT/res.zip" --java "$OUT/gen" -A "$ROOT/app/src/main/assets" \
  --min-sdk-version 21 --target-sdk-version 34 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" --auto-add-overlay

find "$ROOT/app/src/main/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -nowarn \
  -bootclasspath "$PLATFORM" -d "$OUT/classes" @"$OUT/sources.txt"

find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$BT/d8" --min-api 21 --lib "$PLATFORM" --output "$OUT/dex" @"$OUT/classes.txt"
cp "$OUT/base.apk" "$OUT/unsigned.apk"
( cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex )
"$BT/zipalign" -p -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
echo "unsigned APK: $OUT/aligned.apk  ($VERSION_NAME / $VERSION_CODE)"
