#!/usr/bin/env sh
# Compila, instala en el celular conectado por ADB y abre la app.
set -e
cd "$(dirname "$0")/.."

export JAVA_HOME="${JAVA_HOME:-$HOME/android-dev/toolchain/jdk-21.0.13.1+2}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-dev/sdk}"

if [ -x ./gradlew ]; then
    ./gradlew :app:assembleDebug
else
    gradle :app:assembleDebug
fi

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n mdv.chess.app/.MainActivity
