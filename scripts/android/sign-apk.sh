#!/bin/sh
# Sign an unsigned APK with the local release keystore.
# Keystore + credentials live outside the repo in ../keystore/ (chmod 600).
set -eu
BASE="$(cd "$(dirname "$0")/../../.." && pwd)"
ENV_FILE="$BASE/keystore/signing.env"
[ -f "$ENV_FILE" ] || { echo "Missing $ENV_FILE" >&2; exit 1; }
. "$ENV_FILE"
APK="${1:?Usage: sign-apk.sh app-release-unsigned.apk}"
APKSIGNER="${APKSIGNER:-/root/.buddy/work/chats/obscura-poora-code-zip-4e9423/tools/sdk/build-tools/34.0.0/apksigner}"
[ -x "$APKSIGNER" ] || { echo "apksigner not found: $APKSIGNER" >&2; exit 1; }
OUT="${2:-${APK%.apk}-signed.apk}"
"$APKSIGNER" sign \
  --ks "$OBSCURA_STORE_FILE" \
  --ks-type "${OBSCURA_STORE_TYPE:-PKCS12}" \
  --ks-pass "pass:$OBSCURA_STORE_PASSWORD" \
  --ks-key-alias "$OBSCURA_KEY_ALIAS" \
  --key-pass "pass:$OBSCURA_KEY_PASSWORD" \
  --out "$OUT" "$APK"
"$APKSIGNER" verify --print-certs "$OUT"
echo "Signed APK: $OUT"
