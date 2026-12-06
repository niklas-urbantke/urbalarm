#!/usr/bin/env bash
# Baut die signierte APK lokal und legt sie als Release im lokalen Forgejo an. Forgejo hat hier
# keinen Actions-Runner, deshalb läuft der Build auf diesem Rechner. Danach werden die lokalen
# Build-Ausgaben aufgeräumt.
#
# Voraussetzungen:
#   - git-Remote "forgejo", aktueller Commit ist dorthin gepusht
#   - keystore.properties (scripts/create-keystore.sh)
#   - API-Token in FORGEJO_TOKEN oder in ~/.config/urbalarm/forgejo-token
#   - FORGEJO_URL, falls Forgejo nicht unter http://127.0.0.1:3000 läuft
set -euo pipefail

cd "$(dirname "$0")/.."
forgejo_url="${FORGEJO_URL:-http://127.0.0.1:3000}"
token="${FORGEJO_TOKEN:-$(cat "$HOME/.config/urbalarm/forgejo-token" 2>/dev/null || true)}"
[[ -n "$token" ]] || { echo "Kein Forgejo-Token gefunden" >&2; exit 1; }
[[ -f keystore.properties ]] || { echo "keystore.properties fehlt, zuerst scripts/create-keystore.sh" >&2; exit 1; }

# owner/repo aus der Remote-URL, egal ob https://host/owner/repo.git oder git@host:owner/repo.git
remote="$(git remote get-url forgejo)"
repo_path="$(echo "$remote" | sed -E 's#^(https?://[^/]+/|[^@]+@[^:]+:|ssh://[^/]+/)##; s#\.git$##')"

git fetch -q forgejo
if ! git branch -r --contains HEAD | grep -q "forgejo/"; then
    echo "Aktueller Commit ist noch nicht nach forgejo gepusht" >&2
    exit 1
fi

version="$(./gradlew -q printVersionName)"
tag="v$version"
apk_name="urbalarm-$tag.apk"

./gradlew testDebugUnitTest assembleRelease
apk="app/build/outputs/apk/release/app-release.apk"
[[ -f "$apk" ]] || { echo "Signierte APK fehlt, ist keystore.properties korrekt?" >&2; exit 1; }

api="$forgejo_url/api/v1/repos/$repo_path"
release_id=$(curl -sf -X POST "$api/releases" \
    -H "Authorization: token $token" -H "Content-Type: application/json" \
    -d "{\"tag_name\":\"$tag\",\"name\":\"urbalarm $tag\",\"target_commitish\":\"$(git rev-parse HEAD)\"}" \
    | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])')

curl -sf -X POST "$api/releases/$release_id/assets?name=$apk_name" \
    -H "Authorization: token $token" -F "attachment=@$apk" >/dev/null

echo "Release $tag in Forgejo angelegt: $forgejo_url/$repo_path/releases/tag/$tag"

# Aufräumen: lokale Build-Ausgaben und Gradle-Daemon
./gradlew -q clean
./gradlew -q --stop
