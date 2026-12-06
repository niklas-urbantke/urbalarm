#!/usr/bin/env bash
# Löscht nach einem Release alle Artifacts und Caches der GitHub Actions, damit kein
# Actions-Speicher liegen bleibt. Aufruf: scripts/cleanup-github-actions.sh [owner/repo]
set -euo pipefail

repo="${1:-$(gh repo view --json nameWithOwner -q .nameWithOwner)}"

artifacts=$(gh api --paginate "repos/$repo/actions/artifacts" -q '.artifacts[].id')
for id in $artifacts; do
    gh api -X DELETE "repos/$repo/actions/artifacts/$id" >/dev/null
done
echo "Artifacts gelöscht: $(echo "$artifacts" | grep -c . || true)"

caches=$(gh api --paginate "repos/$repo/actions/caches" -q '.actions_caches[].id')
for id in $caches; do
    gh api -X DELETE "repos/$repo/actions/caches/$id" >/dev/null
done
echo "Caches gelöscht: $(echo "$caches" | grep -c . || true)"
