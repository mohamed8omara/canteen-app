#!/usr/bin/env bash
# Signs the built APK with the canteen keystore and checks the certificate.
#   KEYSTORE=/path/canteen.p12 KEY_ALIAS=canteen KEYSTORE_PASS_FILE=/path/pass ./scripts/sign.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SDK="${ANDROID_SDK_ROOT:-/tmp/asdk}"
BT="$SDK/build-tools/34.0.0"
EXPECTED="756f5b321f523001a6f75f565d5cf3cd5cfb7bf22d8eb757bc4c050478065133"

: "${KEYSTORE:?set KEYSTORE}"
: "${KEY_ALIAS:?set KEY_ALIAS}"
: "${KEYSTORE_PASS_FILE:?set KEYSTORE_PASS_FILE}"
PASS="$(cat "$KEYSTORE_PASS_FILE")"

INFO="$ROOT/app/src/main/java/com/a2/canteen/BuildInfo.java"
VERSION_NAME="$(sed -n 's/.*VERSION_NAME = "\([^"]*\)".*/\1/p' "$INFO")"
VERSION_CODE="$(sed -n 's/.*VERSION_CODE = \([0-9]*\).*/\1/p' "$INFO")"

"$ROOT/scripts/compile.sh"
APK="$ROOT/build/canteen-$VERSION_NAME-$VERSION_CODE.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --out "$APK" "$ROOT/build/aligned.apk"
"$BT/apksigner" verify --print-certs "$APK" > "$ROOT/build/certs.txt"
CERT="$(grep -o 'SHA-256 digest: [0-9a-f]*' "$ROOT/build/certs.txt" | head -1 | awk '{print $3}')"
echo "certificate SHA-256: $CERT"
if [ "$CERT" != "$EXPECTED" ]; then
  echo "WRONG SIGNING KEY — the update would not install over 1.0.0. Stopping." >&2
  exit 2
fi
echo "signature matches 1.0.0"
sha256sum "$APK"
echo "APK: $APK"
