#!/bin/sh
# build-arkui.sh [install] — build the native ArkUI comparison HAP (and optionally sign-free install it on the emulator).
set -e
T=${HM_TOOLS:-$HOME/.cache/hmcompose-tools/sdk-26.0.1/command-line-tools}
export DEVECO_SDK_HOME=$T/sdk
export JAVA_HOME=${JAVA_HOME:-$HOME/.local/opt/jdk17}
export PATH=$T/bin:$T/tool/node/bin:$JAVA_HOME/bin:$PATH
export LD_LIBRARY_PATH=$T/sdk/default/openharmony/ets/build-tools/ets-loader/bin/ark/build/bin
cd "$(dirname "$0")/../example-arkui"
hvigorw --mode module -p module=entry@default -p product=default -p buildMode=debug assembleHap --no-daemon > build/hap-build.log 2>&1 || { grep -A8 ERROR build/hap-build.log | head -60; exit 1; }
HAP=entry/build/default/outputs/default/entry-default-unsigned.hap
echo "$HAP"
if [ "$1" = install ]; then
  HDC=$T/sdk/default/openharmony/toolchains/hdc
  "$HDC" -t "${HM_TARGET:-127.0.0.1:15555}" install -r "$HAP"
fi
