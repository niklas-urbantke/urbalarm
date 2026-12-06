#!/usr/bin/env bash
# Hinterlegt den Keystore als Secrets im GitHub-Repo, damit die Release-Action signieren kann.
# Aufruf: scripts/upload-github-secrets.sh <owner/repo>
set -euo pipefail

repo="${1:?Repo angeben, z. B. owner/urbalarm}"
properties="$(cd "$(dirname "$0")/.." && pwd)/keystore.properties"
[[ -f "$properties" ]] || { echo "keystore.properties fehlt, zuerst scripts/create-keystore.sh" >&2; exit 1; }

value() { grep "^$1=" "$properties" | cut -d= -f2-; }

base64 -w0 "$(value storeFile)" | gh secret set URBALARM_KEYSTORE_BASE64 --repo "$repo"
value storePassword | gh secret set URBALARM_KEYSTORE_PASSWORD --repo "$repo"
value keyAlias | gh secret set URBALARM_KEY_ALIAS --repo "$repo"
value keyPassword | gh secret set URBALARM_KEY_PASSWORD --repo "$repo"
echo "Secrets in $repo hinterlegt."
