#!/usr/bin/env bash
# Creates the GitHub release v1.1.0 on mohamed8omara/canteen-app and uploads the APK.
#   GH_TOKEN_FILE=/path/to/token NOTES_FILE=/path/to/notes.md ./scripts/publish.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
TOK="$(cat "${GH_TOKEN_FILE:?set GH_TOKEN_FILE}")"
APK="${APK:-$ROOT/build/canteen-1.1.0-2.apk}"
TAG="v1.1.0"
REPO="mohamed8omara/canteen-app"

[ -f "$APK" ] || { echo "missing APK: $APK" >&2; exit 1; }

python3 - "$APK" "${NOTES_FILE:-}" "$TAG" > /tmp/release-body.json <<'PY'
import json, sys
apk, notes_file, tag = sys.argv[1], sys.argv[2], sys.argv[3]
notes = ""
if notes_file:
    notes = open(notes_file, encoding="utf-8").read()
print(json.dumps({"tag_name": tag, "name": tag, "body": notes, "draft": False, "prerelease": False}, ensure_ascii=False))
PY

code=$(curl -s -o /tmp/release.json -w "%{http_code}" -X POST \
  -H "Authorization: Bearer $TOK" -H "Accept: application/vnd.github+json" \
  --data @/tmp/release-body.json \
  "https://api.github.com/repos/$REPO/releases")
echo "create release http $code"
if [ "$code" != "201" ]; then cat /tmp/release.json; exit 1; fi

UPLOAD=$(jq -r '.upload_url' /tmp/release.json | sed 's/{?name,label}//')
NAME=$(basename "$APK")
code=$(curl -s -o /tmp/asset.json -w "%{http_code}" -X POST \
  -H "Authorization: Bearer $TOK" -H "Content-Type: application/vnd.android.package-archive" \
  --data-binary @"$APK" "$UPLOAD?name=$NAME")
echo "upload asset http $code"
jq -r '.browser_download_url // .message' /tmp/asset.json
