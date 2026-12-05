#!/bin/sh
# android-shot.sh OUT.png — capture the connected Android phone screen.
set -e
OUT=${1:?usage: android-shot.sh out.png}
ADB=${ADB:-$HOME/Android/Sdk/platform-tools/adb}
"$ADB" ${ANDROID_SERIAL:+-s "$ANDROID_SERIAL"} exec-out screencap -p > "$OUT"
echo "$OUT"
