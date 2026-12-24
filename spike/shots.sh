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

size_out="$(adb shell wm size | tr -d '\r')"
printf 'wm size:\n%s\n' "$size_out"
density_out="$(adb shell wm density | tr -d '\r')"
printf 'wm density:\n%s\n' "$density_out"

size_wh="$(printf '%s\n' "$size_out" | sed -n 's/.*Override size: *\([0-9][0-9]*\)x\([0-9][0-9]*\).*/\1 \2/p' | head -n1)"
if [[ -z "$size_wh" ]]; then
  size_wh="$(printf '%s\n' "$size_out" | sed -n 's/.*Physical size: *\([0-9][0-9]*\)x\([0-9][0-9]*\).*/\1 \2/p' | head -n1)"
fi
SW=""
SH=""
if [[ -n "$size_wh" ]]; then
  read -r SW SH <<< "$size_wh"
fi
SW="${SW:-1344}"
SH="${SH:-2992}"

dens="$(printf '%s\n' "$density_out" | sed -n 's/.*Override density: *\([0-9][0-9]*\).*/\1/p' | head -n1)"
if [[ -z "$dens" ]]; then
  dens="$(printf '%s\n' "$density_out" | sed -n 's/.*Physical density: *\([0-9][0-9]*\).*/\1/p' | head -n1)"
fi
DENS="${dens:-480}"

printf 'Using SW=%s SH=%s DENS=%s\n' "$SW" "$SH" "$DENS"

dump_ui() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb exec-out cat /sdcard/ui.xml
}

find_center() {
  local needle="$1" ui node bounds x1 y1 x2 y2
  ui="$(dump_ui | tr -d '\r')"
  node="$(printf '%s\n' "$ui" | grep -o '<node[^>]*>' | grep -F -- "$needle" | head -n1)"
  [[ -z "$node" ]] && return 0
  bounds="$(printf '%s\n' "$node" | sed -n 's/.*bounds="\[\([0-9][0-9]*\),\([0-9][0-9]*\)\]\[\([0-9][0-9]*\),\([0-9][0-9]*\)\]".*/\1 \2 \3 \4/p')"
  [[ -z "$bounds" ]] && return 0
  read -r x1 y1 x2 y2 <<< "$bounds"
  echo "$(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 ))"
}

tap_desc() {
  local needle="$1" pos x y
  pos="$(find_center "$needle")"
  [[ -z "$pos" ]] && return 1
  read -r x y <<< "$pos"
  adb shell input tap "$x" "$y"
}

adb logcat -c

if ! adb install -r out/spike.apk; then
  echo "ERROR: adb install failed" >&2
  exit 1
fi

adb shell am start -n dev.vellum.spike/.Look

sleep 8
adb exec-out screencap -p > shots/1.png

# Swipe left until the App Library search field appears; count swipes as N.
N=0
i=0
while (( i < 4 )); do
  ui="$(dump_ui | tr -d '\r')"
  if printf '%s' "$ui" | grep -qF 'Buscar en la Biblioteca de apps'; then
    break
  fi
  adb shell input swipe $((SW*9/10)) $((SH/2)) $((SW/10)) $((SH/2)) 180
  N=$((N + 1))
  sleep 1.5
  i=$((i + 1))
done
if (( N < 1 )); then
  N=1
fi

# Go back right N times to home page 1, then left N-1 times to the last home page.
for ((k=0; k<N; k++)); do
  adb shell input swipe $((SW/10)) $((SH/2)) $((SW*9/10)) $((SH/2)) 180
  sleep 1.5
done
for ((k=0; k<N-1; k++)); do
  adb shell input swipe $((SW*9/10)) $((SH/2)) $((SW/10)) $((SH/2)) 180
  sleep 1.5
done

# Mid-drag from the last home page into the App Library; capture before UP.
start_x=$(( SW * 85 / 100 ))
end_x=$(( SW * 45 / 100 ))
mid_y=$(( SH / 2 ))
adb shell input motionevent DOWN "$start_x" "$mid_y"
last_x="$start_x"
for ((s=1; s<=8; s++)); do
  x=$(( start_x + (end_x - start_x) * s / 8 ))
  adb shell input motionevent MOVE "$x" "$mid_y"
  last_x="$x"
  sleep 0.2
done
adb exec-out screencap -p > shots/2.png
adb shell input motionevent UP "$last_x" "$mid_y"
sleep 2

# App Library at rest; verify the search field is present, else swipe once more.
ui="$(dump_ui | tr -d '\r')"
if ! printf '%s' "$ui" | grep -qF 'Buscar en la Biblioteca de apps'; then
  adb shell input swipe $((SW*9/10)) $((SH/2)) $((SW/10)) $((SH/2)) 180
  sleep 1.5
fi
adb exec-out screencap -p > shots/3.png

# Whole category, if a small grid exists.
if tap_desc "Ver "; then
  sleep 1
  adb exec-out screencap -p > shots/4.png
  adb shell input keyevent KEYCODE_BACK
  sleep 1
else
  echo "no small grid"
fi

# Search field, then type a query.
tap_desc "Buscar en la Biblioteca de apps"
sleep 2
adb exec-out screencap -p > shots/5.png

adb shell input text cal
sleep 1.5
adb exec-out screencap -p > shots/6.png

adb shell input keyevent KEYCODE_BACK
sleep 1
adb shell input keyevent KEYCODE_BACK
sleep 1
sleep 1
adb exec-out screencap -p > shots/7.png

adb logcat -d > shots/logcat.txt

block="$(grep -A 30 "FATAL EXCEPTION" shots/logcat.txt || true)"
if printf '%s\n' "$block" | grep -q "Process: dev.vellum.spike"; then
  echo "==> crash detected in dev.vellum.spike" >&2
  printf '%s\n' "$block"
  exit 1
fi

echo "==> no crash in dev.vellum.spike"
exit 0
