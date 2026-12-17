#!/usr/bin/env bash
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
  --java "$OUT/gen" -A app/src/main/assets --version-code 8 --version-name 1.7 --min-sdk-version 26 --target-sdk-version 34 \
  "$OUT/res.zip"
find app/src/main/java "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f satu-pintu.keystore ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore satu-pintu.keystore \
    -alias satupintu -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass oliviagalery -keypass oliviagalery \
    -dname "CN=Satu Pintu Olivia Galery Kediri, O=Olivia Galery Kediri, C=ID"
fi
"$BT/apksigner" sign --ks satu-pintu.keystore \
  --ks-pass pass:oliviagalery --key-pass pass:oliviagalery \
  --out Satu-Pintu-Olivia.apk "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose Satu-Pintu-Olivia.apk
ls -la Satu-Pintu-Olivia.apk
