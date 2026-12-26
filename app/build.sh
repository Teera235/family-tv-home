#!/bin/bash
# Builds app/putv.apk without Gradle: javac, d8, aapt2, apksigner. Needs ANDROID_HOME and Java 11+.
set -euo pipefail; cd "$(dirname "$0")"
[ -f src/main/assets/www/config.js ] || { echo "Run python3 tools/make_assets.py first"; exit 1; }
S=${ANDROID_HOME:-/opt/android-sdk}; T=$S/build-tools/34.0.0; J=$S/platforms/android-34/android.jar; B=$(mktemp -d)
mkdir -p "$B/c" "$B/d"
"$T/aapt2" compile --dir src/main/res -o "$B/res.zip"
"$T/aapt2" link -I "$J" --manifest src/main/AndroidManifest.xml -A src/main/assets -0 woff2 -o "$B/a.apk" "$B/res.zip"
javac -parameters -Xlint:-options -source 11 -target 11 -classpath "$J" -d "$B/c" src/main/java/com/teerathap/putv/*.java
"$T/d8" --release --min-api 26 --lib "$J" --output "$B/d" $(find "$B/c" -name '*.class')
(cd "$B/d" && zip -q "$B/a.apk" classes.dex)
"$T/zipalign" -f 4 "$B/a.apk" "$B/b.apk"
[ -f putv.keystore ] || keytool -genkeypair -keystore putv.keystore -storepass putv-home -alias putv -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=PuTV" 2>/dev/null
"$T/apksigner" sign --ks putv.keystore --ks-pass pass:putv-home --out putv.apk "$B/b.apk"
"$T/apksigner" verify --min-sdk-version 26 putv.apk; ls -l putv.apk
