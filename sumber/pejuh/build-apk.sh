#!/usr/bin/env bash
# Build APK Pejuh & Olivia AI tanpa Gradle: aapt2 + javac + d8 + zipalign + apksigner.
# Butuh: JDK 17, Android SDK platform 34 + build-tools 34.0.0.
# Pakai: JAVA_HOME=... ANDROID_SDK=... ./build-apk.sh
set -euo pipefail
cd "$(dirname "$0")"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_SDK:?set ANDROID_SDK}"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
OUT=build
rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --java "$OUT/gen" --version-code 5 --version-name 1.4 --min-sdk-version 26 --target-sdk-version 34 \
  "$OUT/res.zip"

find app/src/main/java "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" @"$OUT/sources.txt"

"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ ! -f pejuh-olivia.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore pejuh-olivia.keystore \
    -alias pejuh -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass oliviagalery -keypass oliviagalery \
    -dname "CN=Pejuh Olivia Galery Kediri, O=Olivia Galery Kediri, C=ID"
fi
"$BT/apksigner" sign --ks pejuh-olivia.keystore \
  --ks-pass pass:oliviagalery --key-pass pass:oliviagalery \
  --out Pejuh-Olivia-AI.apk "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose Pejuh-Olivia-AI.apk
ls -la Pejuh-Olivia-AI.apk
