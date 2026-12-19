#!/usr/bin/env sh
# Compila y ejecuta la verificación del núcleo de ajedrez sin Gradle.
# El núcleo vive empaquetado en app/libs/mdv-chess-core.jar (recuperado de la APK original).
set -e
cd "$(dirname "$0")/.."

JAVA_HOME="${JAVA_HOME:-$HOME/android-dev/toolchain/jdk-21.0.13.1+2}"
ANDROID_HOME="${ANDROID_HOME:-$HOME/android-dev/sdk}"
JAVAC="$JAVA_HOME/bin/javac"
JAVA="$JAVA_HOME/bin/java"
STDLIB=$(find "$HOME/.gradle" -name "kotlin-stdlib-2*.jar" 2>/dev/null | sort -V | tail -1)
ANDROID_JAR="$ANDROID_HOME/platforms/android-36/android.jar"
CORE=app/libs/mdv-chess-core.jar
OUT=/tmp/mdv-core-check

rm -rf "$OUT"
mkdir -p "$OUT"

"$JAVAC" -nowarn -cp "$CORE:$STDLIB:$ANDROID_JAR" -d "$OUT" tools/core-test/CoreTest.java
"$JAVA" -cp "$OUT:$CORE:$STDLIB" CoreTest
