#!/usr/bin/env bash
# Steuert urbalarm per ADB, auch während der Sperrfrist. Beispiele:
#   scripts/urbalarm-adb.sh status
#   scripts/urbalarm-adb.sh add 06:30 mo,di,mi,do,fr
#   scripts/urbalarm-adb.sh stop-active
# Mehrere Geräte: ANDROID_SERIAL=<seriennummer> scripts/urbalarm-adb.sh list
set -euo pipefail

if [[ $# -lt 1 ]]; then
    set -- help
fi

method="$1"
shift
args=("--uri" "content://de.urbalarm.adb" "--method" "$method")
if [[ $# -gt 0 ]]; then
    # Alle weiteren Wörter als ein Argument, in einfache Anführungszeichen für die Geräte-Shell
    joined="$*"
    args+=("--arg" "'${joined//\'/\'\\\'\'}'")
fi

# content call gibt "Result: Bundle[{output=...}]" aus, hier bleibt nur der Text übrig
adb shell content call "${args[@]}" | sed -e 's/^Result: Bundle\[{output=//' -e 's/}\]$//'
