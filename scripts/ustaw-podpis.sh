#!/data/data/com.termux/files/usr/bin/bash
# Jednorazowo: tworzy stały klucz podpisu na telefonie i zapisuje go w sekretach GitHuba.
set -euo pipefail
REPO=wupiotr11-byte/Mosconidsp
KEY="$HOME/mosconi-release.jks"
PROPS="$HOME/.mosconi-signing.properties"

pkg install -y openjdk-17 gh openssl-tool
gh auth status >/dev/null 2>&1 || gh auth login

if [ ! -f "$KEY" ]; then
  PASS=$(openssl rand -hex 24)
  umask 077
  printf 'MOSCONI_KEYSTORE=%s\nMOSCONI_PASSWORD=%s\n' "$KEY" "$PASS" > "$PROPS"
  keytool -genkeypair -keystore "$KEY" -alias mosconi -keyalg RSA -keysize 4096 -validity 10000 \
    -storepass "$PASS" -keypass "$PASS" -dname "CN=MosconiDSP"
fi

PASS=$(sed -n 's/^MOSCONI_PASSWORD=//p' "$PROPS")
base64 "$KEY" | tr -d '\n' | gh secret set KEYSTORE_BASE64 -R "$REPO"
printf '%s' "$PASS" | gh secret set KEYSTORE_PASSWORD -R "$REPO"

echo "Gotowe. Zrób kopię plików $KEY i $PROPS w bezpiecznym miejscu."
