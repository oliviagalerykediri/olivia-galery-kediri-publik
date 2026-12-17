#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/.android-build/jdk-17.0.21.1+2}"; export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_SDK:-$HOME/workspace/.android-build/sdk}"
BT="$SDK/build-tools/34.0.0"; ANDROID_JAR="$SDK/platforms/android-34/android.jar"
OUT=build; rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$ANDROID_JAR" --manifest app/src/main/AndroidManifest.xml --java "$OUT/gen" -A app/src/main/assets --version-code 4 --version-name 2.1 --min-sdk-version 26 --target-sdk-version 34 "$OUT/res.zip"
find app/src/main/java "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -classpath "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class') libs/webkit-classes.jar
cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f browser.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore browser.keystore -alias browser -keyalg RSA -keysize 2048 -validity 10000 -storepass oliviagalery -keypass oliviagalery -dname "CN=Browser Ringan Olivia Galery Kediri, O=Olivia Galery Kediri, C=ID"
fi
"$BT/apksigner" sign --ks browser.keystore --ks-pass pass:oliviagalery --key-pass pass:oliviagalery --out Browser-Ringan-Olivia.apk "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose Browser-Ringan-Olivia.apk
ls -la Browser-Ringan-Olivia.apk
