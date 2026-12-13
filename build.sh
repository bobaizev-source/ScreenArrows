#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
BT=${BT:-"$ANDROID_HOME/build-tools/35.0.0"}
API=${API:-"$ANDROID_HOME/platforms/android-35/android.jar"}
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes"
"$BT/aapt2" compile --dir res -o "$work/res.zip"
"$BT/aapt2" link -I "$API" --manifest AndroidManifest.xml -o "$work/base.apk" "$work/res.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$API:$BT/core-lambda-stubs.jar" -d "$work/classes" src/*.java
"$BT/d8" --min-api 26 --lib "$API" --output "$work" "$work"/classes/app/screenarrows/overlay/*.class
zip -qj "$work/base.apk" "$work/classes.dex"
"$BT/zipalign" -f -p 4 "$work/base.apk" "$work/aligned.apk"
if [[ ! -f debug.keystore ]]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=ScreenArrows Debug"
fi
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --out ScreenArrows.apk "$work/aligned.apk"
"$BT/apksigner" verify --verbose ScreenArrows.apk
"$BT/aapt" dump badging ScreenArrows.apk | sed -n "1,25p"
