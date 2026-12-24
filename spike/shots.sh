#!/usr/bin/env bash
set -u

cd "$(dirname "${BASH_SOURCE[0]}")"
mkdir -p shots

adb wait-for-device

waited=0
while [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != "1" ]]; do
  if (( waited >= 120 )); then
    echo "ERROR: emulator did not finish booting within 120s" >&2
    exit 1
  fi
  sleep 2
  waited=$((waited + 2))
done

adb shell wm size 1344x2992
adb shell wm density 480
adb logcat -c

if ! adb install -r out/spike.apk; then
  echo "ERROR: adb install failed" >&2
  exit 1
fi

adb shell am start -n dev.vellum.spike/.Look

sleep 8
adb exec-out screencap -p > shots/1.png

# Slow drag from right to left; capture before UP.
adb shell input motionevent DOWN 1100 1200
for x in 1050 1000 950 900 850 800 750 700 650; do
  adb shell input motionevent MOVE "$x" 1200
  sleep 0.2
done
adb exec-out screencap -p > shots/2.png
adb shell input motionevent UP 650 1200

sleep 2
adb exec-out screencap -p > shots/3.png

adb logcat -d > shots/logcat.txt

block="$(grep -A 30 "FATAL EXCEPTION" shots/logcat.txt || true)"
if printf '%s\n' "$block" | grep -q "Process: dev.vellum.spike"; then
  echo "==> crash detected in dev.vellum.spike" >&2
  printf '%s\n' "$block"
  exit 1
fi

echo "==> no crash in dev.vellum.spike"
exit 0
