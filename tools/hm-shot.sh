#!/bin/sh
# hm-shot.sh OUT.png — capture the HarmonyOS emulator screen (hdc target 127.0.0.1:15555 by default).
set -e
OUT=${1:?usage: hm-shot.sh out.png}
HDC=${HDC:-$HOME/.cache/hmcompose-tools/sdk-26.0.1/command-line-tools/sdk/default/openharmony/toolchains/hdc}
T=${HM_TARGET:-127.0.0.1:15555}
"$HDC" -t "$T" shell "snapshot_display -f /data/local/tmp/hm-shot.jpeg" >/dev/null
"$HDC" -t "$T" file recv /data/local/tmp/hm-shot.jpeg "$OUT.jpeg" >/dev/null
magick "$OUT.jpeg" "$OUT" && rm -f "$OUT.jpeg"
echo "$OUT"
