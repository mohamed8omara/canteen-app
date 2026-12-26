#!/usr/bin/env bash
# Builds a signed release APK without Gradle:
# aapt2 -> javac -> d8 -> zipalign -> apksigner.
#
# Needs: JDK 17 (JAVA_HOME), Android SDK build-tools 34 + platform android-34
# (ANDROID_SDK_ROOT), and the signing key:
#   KEYSTORE=/path/canteen.p12 KEY_ALIAS=canteen KEYSTORE_PASS_FILE=/path/pass ./build.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
JAVA_HOME="${JAVA_HOME:-/workspace/jdk}"
SDK="${ANDROID_SDK_ROOT:-/tmp/asdk}"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-34/android.jar"
OUT="$ROOT/build"

: "${KEYSTORE:?set KEYSTORE to the signing keystore path}"
: "${KEY_ALIAS:?set KEY_ALIAS to the key alias}"
if [ -n "${KEYSTORE_PASS_FILE:-}" ]; then
  KEYSTORE_PASS="$(cat "$KEYSTORE_PASS_FILE")"
fi
: "${KEYSTORE_PASS:?set KEYSTORE_PASS or KEYSTORE_PASS_FILE}"

INFO="$ROOT/app/src/main/java/com/a2/canteen/BuildInfo.java"
VERSION_NAME="$(sed -n 's/.*VERSION_NAME = "\([^"]*\)".*/\1/p' "$INFO")"
VERSION_CODE="$(sed -n 's/.*VERSION_CODE = \([0-9]*\).*/\1/p' "$INFO")"
if [ -z "$VERSION_NAME" ] || [ -z "$VERSION_CODE" ]; then
  echo "could not read the version from BuildInfo.java" >&2
  exit 1
fi
echo "building $VERSION_NAME ($VERSION_CODE)"

mkdir -p "$ROOT/app/src/main/assets"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

"$BT/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/res.zip"

"$BT/aapt2" link \
  -o "$OUT/base.apk" \
  -I "$PLATFORM" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
  -R "$OUT/res.zip" \
  --java "$OUT/gen" \
  -A "$ROOT/app/src/main/assets" \
  --min-sdk-version 21 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  --auto-add-overlay

find "$ROOT/app/src/main/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -nowarn \
  -bootclasspath "$PLATFORM" -d "$OUT/classes" @"$OUT/sources.txt"

find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$BT/d8" --min-api 21 --lib "$PLATFORM" --output "$OUT/dex" @"$OUT/classes.txt"

cp "$OUT/base.apk" "$OUT/unsigned.apk"
( cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex )

"$BT/zipalign" -p -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

APK="$OUT/canteen-$VERSION_NAME-$VERSION_CODE.apk"
"$BT/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KEYSTORE_PASS" \
  --key-pass "pass:$KEYSTORE_PASS" \
  --out "$APK" \
  "$OUT/aligned.apk"

"$BT/apksigner" verify --print-certs "$APK" | head -5
echo
echo "APK: $APK"
