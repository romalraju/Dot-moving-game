#!/usr/bin/env bash
# Builds dist/FenceRace.apk: the game page inside a WebView app, with AdMob ads.
# Needs a JDK 17+, Gradle 8.9+ and the Android SDK (platforms;android-34, build-tools) at $ANDROID_HOME.
# Ad IDs live in android/gradle.properties.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; ROOT="$(dirname "$HERE")"
: "${ANDROID_HOME:?set ANDROID_HOME to your Android SDK}"
G="$HERE/build"; rm -rf "$G/gen-assets" "$G/gen-res"; mkdir -p "$G/gen-assets/fonts" "$G/gen-res" "$ROOT/dist"

# 1. the page, with its fonts bundled so the app works offline
cp "$ROOT/peerjs.min.js" "$G/gen-assets/"
cp "$HERE"/fonts/*.woff2 "$G/gen-assets/fonts/"
python3 - "$ROOT/index.html" "$HERE/fonts/fonts.css" "$G/gen-assets/index.html" <<'PY'
import sys,re
page,css,out=sys.argv[1:]
s=open(page,encoding='utf-8').read()
s=re.sub(r'<link rel="preconnect"[^>]*>\n?','',s)
s=re.sub(r'<link href="https://fonts\.googleapis\.com[^>]*>','<style>\n'+open(css).read()+'</style>',s)
assert 'fonts.googleapis' not in s
open(out,'w',encoding='utf-8').write(s)
PY

# 2. launcher icons
python3 "$HERE/make_icons.py" "$G/gen-res" && rm -f "$G/gen-res/icon-512.png"

# 3. signing key, created once and kept in android/keystore (not in git)
KS="$HERE/keystore/fencerace.jks"
if [ ! -f "$KS" ]; then mkdir -p "$(dirname "$KS")"
  keytool -genkeypair -keystore "$KS" -alias fencerace -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass fencerace -keypass fencerace -dname "CN=Fence Race" >/dev/null 2>&1; fi

# 4. build and copy out
echo "sdk.dir=$ANDROID_HOME" > "$HERE/local.properties"
(cd "$HERE" && gradle -q --no-daemon assembleRelease)
cp "$HERE/build/outputs/apk/release/app-release.apk" "$ROOT/dist/FenceRace.apk" 2>/dev/null \
  || cp "$HERE"/build/outputs/apk/release/*.apk "$ROOT/dist/FenceRace.apk"
ls -la "$ROOT/dist/FenceRace.apk"
