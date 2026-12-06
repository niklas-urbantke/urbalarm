#!/usr/bin/env bash
# Legt einmalig den Signatur-Keystore für Release-Builds an, außerhalb des Repos, und schreibt
# keystore.properties (steht in .gitignore). Ohne diesen Keystore lassen sich spätere Versionen
# nicht als Update über eine installierte App spielen, also gut aufbewahren und sichern.
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/.." && pwd)"
keystore_dir="${URBALARM_KEYSTORE_DIR:-$HOME/.config/urbalarm}"
keystore="$keystore_dir/urbalarm-release.jks"
properties="$repo_root/keystore.properties"
alias_name="urbalarm"

if [[ -e "$keystore" || -e "$properties" ]]; then
    echo "Keystore oder keystore.properties existiert bereits, nichts geändert." >&2
    exit 1
fi

mkdir -p "$keystore_dir"
chmod 700 "$keystore_dir"
password="$(openssl rand -base64 32 | tr -d '/+=' | cut -c1-32)"

keytool -genkeypair -v \
    -keystore "$keystore" -storetype PKCS12 \
    -alias "$alias_name" -keyalg RSA -keysize 4096 -validity 36500 \
    -storepass "$password" -keypass "$password" \
    -dname "CN=urbalarm"
chmod 600 "$keystore"

cat > "$properties" <<PROPS
storeFile=$keystore
storePassword=$password
keyAlias=$alias_name
keyPassword=$password
PROPS
chmod 600 "$properties"

echo "Keystore: $keystore"
echo "Zugangsdaten: $properties (nicht im Repo)"
echo "Für GitHub-Releases danach einmal: scripts/upload-github-secrets.sh <owner/repo>"
