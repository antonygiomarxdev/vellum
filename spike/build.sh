#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

if [[ -z "${ANDROID_HOME:-}" ]]; then
  echo "ERROR: ANDROID_HOME is not set" >&2
  exit 1
fi

if [[ ! -d "$ANDROID_HOME" ]]; then
  echo "ERROR: ANDROID_HOME does not point to a directory: $ANDROID_HOME" >&2
  exit 1
fi

BUILD_TOOLS_VERSION="$(ls "$ANDROID_HOME/build-tools" | sort -V | tail -1)"
if [[ -z "$BUILD_TOOLS_VERSION" ]]; then
  echo "ERROR: no build-tools installed under $ANDROID_HOME/build-tools" >&2
  exit 1
fi
BUILD_TOOLS="$ANDROID_HOME/build-tools/$BUILD_TOOLS_VERSION"

PLATFORM_VERSION="$(ls "$ANDROID_HOME/platforms" | grep -E '^android-[0-9]+$' | sort -V | tail -1 || true)"
if [[ -z "$PLATFORM_VERSION" ]]; then
  echo "ERROR: no platforms/android-N installed under $ANDROID_HOME/platforms" >&2
  exit 1
fi
ANDROID_JAR="$ANDROID_HOME/platforms/$PLATFORM_VERSION/android.jar"

echo "==> build-tools: $BUILD_TOOLS_VERSION, platform: $PLATFORM_VERSION"

rm -rf out
mkdir -p out/classes out/dex

# 1. Link the manifest into an APK with no resources.
AAPT2_EXTRA_ARGS=()
if [[ -d assets ]]; then
  AAPT2_EXTRA_ARGS+=(-A assets)
fi
"$BUILD_TOOLS/aapt2" link \
  -o out/base.apk \
  --manifest AndroidManifest.xml \
  -I "$ANDROID_JAR" \
  --min-sdk-version 36 \
  --target-sdk-version 36 \
  "${AAPT2_EXTRA_ARGS[@]}"

# 2. Compile Java sources against android.jar.
mapfile -t JAVA_SOURCES < <(find src -name '*.java')
if [[ ${#JAVA_SOURCES[@]} -eq 0 ]]; then
  echo "ERROR: no .java sources found under src" >&2
  exit 1
fi
javac --release 17 -classpath "$ANDROID_JAR" -d out/classes "${JAVA_SOURCES[@]}"

# 3. Dex the classes for API 36.
mapfile -t CLASS_FILES < <(find out/classes -name '*.class')
if [[ ${#CLASS_FILES[@]} -eq 0 ]]; then
  echo "ERROR: no .class files produced" >&2
  exit 1
fi
"$BUILD_TOOLS/d8" --min-api 36 --lib "$ANDROID_JAR" --output out/dex "${CLASS_FILES[@]}"

# 4. Put classes.dex into the APK.
(
  cd out/dex
  if command -v zip >/dev/null 2>&1; then
    zip -j ../base.apk classes.dex >/dev/null
  elif command -v jar >/dev/null 2>&1; then
    jar uf ../base.apk classes.dex
  elif command -v python3 >/dev/null 2>&1; then
    python3 -c 'import sys, zipfile
with zipfile.ZipFile("../base.apk", "a", zipfile.ZIP_DEFLATED) as z:
    z.write("classes.dex", "classes.dex")'
  else
    echo "ERROR: need zip, jar or python3 to add classes.dex to the APK" >&2
    exit 1
  fi
)

# 5. Align.
"$BUILD_TOOLS/zipalign" -f -p 4 out/base.apk out/aligned.apk

# 6. Debug keystore, created on the spot if missing.
if [[ ! -f out/debug.jks ]]; then
  keytool -genkeypair \
    -keystore out/debug.jks \
    -storepass android \
    -keypass android \
    -alias debug \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=Debug"
fi

# 7. Sign.
"$BUILD_TOOLS/apksigner" sign \
  --ks out/debug.jks \
  --ks-pass pass:android \
  --key-pass pass:android \
  --out out/spike.apk \
  out/aligned.apk

# 8. Report.
echo
echo "==> badging (first 3 lines)"
BADGING="$("$BUILD_TOOLS/aapt2" dump badging out/spike.apk)"
head -3 <<< "$BADGING"
echo
echo "==> apk"
ls -l out/spike.apk
