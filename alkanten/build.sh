#!/usr/bin/env bash
# بناء APK موقّع بدون Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_SDK_ROOT:-/workspace/sdk}"
BT="$SDK/34"
PLATFORM="$SDK/platforms/android-34/android.jar"
OUT="$ROOT/build"

: "${KEYSTORE:?set KEYSTORE}"
: "${KEY_ALIAS:=canteen}"
: "${KEYSTORE_PASS_FILE:?set KEYSTORE_PASS_FILE}"
KEYSTORE_PASS="$(cat "$KEYSTORE_PASS_FILE")"

INFO="$ROOT/app/src/main/java/com/a2/alkanten/BuildInfo.java"
VERSION_NAME="$(sed -n 's/.*VERSION_NAME = "\([^"]*\)".*/\1/p' "$INFO")"
VERSION_CODE="$(sed -n 's/.*VERSION_CODE = \([0-9]*\).*/\1/p' "$INFO")"
echo "building $VERSION_NAME ($VERSION_CODE)"

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

"$BT/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/res.zip"
"$BT/aapt2" link \
  -o "$OUT/base.apk" \
  -I "$PLATFORM" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
  -R "$OUT/res.zip" \
  --java "$OUT/gen" \
  --min-sdk-version 21 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  --auto-add-overlay

find "$ROOT/app/src/main/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"${JAVA_HOME:-/workspace/jdk}/bin/javac" -encoding UTF-8 -source 8 -target 8 -nowarn \
  -bootclasspath "$PLATFORM" -d "$OUT/classes" @"$OUT/sources.txt" 2>&1 | grep -v 'bootstrap class path' || true

if [ ! -d "$OUT/classes/com" ]; then echo "COMPILE FAILED"; exit 1; fi

find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$BT/d8" --min-api 21 --lib "$PLATFORM" --output "$OUT/dex" @"$OUT/classes.txt"
cp "$OUT/base.apk" "$OUT/unsigned.apk"
( cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex )
"$BT/zipalign" -p -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

APK="$OUT/alkanten-$VERSION_NAME-$VERSION_CODE.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KEYSTORE_PASS" --key-pass "pass:$KEYSTORE_PASS" \
  --out "$APK" "$OUT/aligned.apk"
"$BT/apksigner" verify --print-certs "$APK" | head -4
echo "APK: $APK"
