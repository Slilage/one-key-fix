#!/bin/bash
set -euo pipefail
: "${JAVA_HOME:?set JAVA_HOME to JDK 17}"
: "${ANDROID_SDK:?set ANDROID_SDK to Android SDK}"
export PATH="$JAVA_HOME/bin:$PATH"
BT=$(ls -d "$ANDROID_SDK"/build-tools/* | sort -V | tail -1)
AJAR="$ANDROID_SDK/platforms/android-34/android.jar"
ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/build"
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/dex"
"$BT/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$AJAR" --manifest "$ROOT/app/src/main/AndroidManifest.xml" --java "$OUT/gen" "$OUT/res.zip" --min-sdk-version 26 --target-sdk-version 34 --version-code 26 --version-name v1.0.6-motion-test
find "$ROOT/app/src/main/java" "$OUT/gen" -name "*.java" > "$OUT/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -classpath "$AJAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --lib "$AJAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name "*.class")
cd "$OUT"
cp unsigned.apk withdex.apk
(cd dex && zip -q ../withdex.apk classes.dex)
"$BT/zipalign" -f -p 4 withdex.apk aligned.apk
echo "BUILD_OK unsigned: $OUT/aligned.apk (sign with your own key)"
