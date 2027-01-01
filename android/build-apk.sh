#!/usr/bin/env bash
# Builds dist/FenceRace.apk: the game page inside a small WebView app.
# Needs a JDK and the Android SDK (build-tools 35.0.0, platforms;android-34) at $ANDROID_HOME.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; ROOT="$(dirname "$HERE")"
: "${ANDROID_HOME:?set ANDROID_HOME to your Android SDK}"
BT="$ANDROID_HOME/build-tools/35.0.0"; JAR="$ANDROID_HOME/platforms/android-34/android.jar"
B="$HERE/build"; rm -rf "$B"; mkdir -p "$B/assets/fonts" "$B/res" "$B/classes" "$ROOT/dist"

# 1. the page, with its fonts bundled so the app works offline
cp "$ROOT/peerjs.min.js" "$B/assets/"
cp "$HERE"/fonts/*.woff2 "$B/assets/fonts/"
python3 - "$ROOT/index.html" "$HERE/fonts/fonts.css" "$B/assets/index.html" <<'PY'
import sys,re
page,css,out=sys.argv[1:]
s=open(page,encoding='utf-8').read()
s=re.sub(r'<link rel="preconnect"[^>]*>\n?','',s)
s=re.sub(r'<link href="https://fonts\.googleapis\.com[^>]*>','<style>\n'+open(css).read()+'</style>',s)
assert 'fonts.googleapis' not in s
open(out,'w',encoding='utf-8').write(s)
PY

# 2. resources and icon
cp -r "$HERE/res/." "$B/res/"
python3 "$HERE/make_icons.py" "$B/res"
"$BT/aapt2" compile --dir "$B/res" -o "$B/res.zip"
"$BT/aapt2" link -o "$B/base.apk" -I "$JAR" --manifest "$HERE/AndroidManifest.xml" -A "$B/assets" \
  --java "$B/gen" --min-sdk-version 24 --target-sdk-version 34 --version-code 1 --version-name 1.0 "$B/res.zip"

# 3. code
javac -nowarn --release 8 -classpath "$JAR" -d "$B/classes" \
  $(find "$HERE/src" "$B/gen" -name '*.java') 2>&1 | grep -v "bootstrap classpath\|^warning\|^1 warning" || true
"$BT/d8" --lib "$JAR" --min-api 24 --release --output "$B" $(find "$B/classes" -name '*.class')
(cd "$B" && cp base.apk unsigned.apk && zip -q unsigned.apk classes.dex)

# 4. align and sign (a local key, created once and kept in android/keystore)
"$BT/zipalign" -f -p 4 "$B/unsigned.apk" "$B/aligned.apk"
KS="$HERE/keystore/fencerace.jks"
if [ ! -f "$KS" ]; then mkdir -p "$(dirname "$KS")"
  keytool -genkeypair -keystore "$KS" -alias fencerace -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass fencerace -keypass fencerace -dname "CN=Fence Race" >/dev/null 2>&1; fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:fencerace --key-pass pass:fencerace --out "$ROOT/dist/FenceRace.apk" "$B/aligned.apk"
"$BT/apksigner" verify "$ROOT/dist/FenceRace.apk" && ls -la "$ROOT/dist/FenceRace.apk"
