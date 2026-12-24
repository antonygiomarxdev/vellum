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

ARR_FAIL=0
SC_FAIL=0

# Screen geometry (all integer math on SW/SH/DENS).
IS=$(( SW * 155 / 1000 ))
CP=$(( SW * 229 / 1000 ))
RP=$(( SW * 247 / 1000 ))
GL=$(( (SW - (3 * CP + IS)) / 2 ))
FT=$(( SW * 214 / 1000 ))

dp() { echo $(( $1 * DENS / 160 )); }

place_xy() {
  local p="$1"
  local x=$(( GL + (p % 4) * CP + IS / 2 ))
  local y=$(( FT + (2 + p / 4) * RP + IS / 2 ))
  echo "$x $y"
}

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

dump_icons() {
  local ui node desc bounds
  ui="$(dump_ui | tr -d '\r')"
  while IFS= read -r node; do
    [[ -z "$node" ]] && continue
    desc="$(printf '%s\n' "$node" | sed -n 's/.*content-desc="\([^"]*\)".*/\1/p')"
    bounds="$(printf '%s\n' "$node" | sed -n 's/.*bounds="\(\[[0-9,]*\]\[[0-9,]*\]\)".*/\1/p')"
    [[ -z "$desc" || -z "$bounds" ]] && continue
    [[ "$desc" == "Buscar en la Biblioteca de apps" ]] && continue
    printf '%s|%s\n' "$desc" "$bounds"
  done < <(printf '%s\n' "$ui" | grep -o '<node[^>]*>') | sort
}

# Innnermost (smallest) content-desc node containing the point (px, py).
find_desc_at() {
  local px="$1" py="$2" ui node desc bounds x1 y1 x2 y2
  local best="" best_area=0 area
  ui="$(dump_ui | tr -d '\r')"
  while IFS= read -r node; do
    [[ -z "$node" ]] && continue
    bounds="$(printf '%s\n' "$node" | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')"
    [[ -z "$bounds" ]] && continue
    read -r x1 y1 x2 y2 <<< "$bounds"
    if (( px >= x1 && px <= x2 && py >= y1 && py <= y2 )); then
      desc="$(printf '%s\n' "$node" | sed -n 's/.*content-desc="\([^"]*\)".*/\1/p')"
      if [[ -n "$desc" && "$desc" != "Buscar en la Biblioteca de apps" ]]; then
        area=$(( (x2 - x1) * (y2 - y1) ))
        if [[ -z "$best" ]] || (( area < best_area )); then
          best="$desc"
          best_area="$area"
        fi
      fi
    fi
  done < <(printf '%s\n' "$ui" | grep -o '<node[^>]*>')
  [[ -n "$best" ]] && printf '%s\n' "$best"
}

adb logcat -c

if ! adb install -r out/spike.apk; then
  echo "ERROR: adb install failed" >&2
  exit 1
fi

adb shell am start -n dev.vellum.spike/.Look --ez selfcheck true

sleep 8
adb exec-out screencap -p > shots/1.png

# ---- Arrangement sequence (home page 1, not editing) ----
REMOVED_DESC=""

dump_icons > shots/arr_before.txt
read -r p1x p1y <<< "$(place_xy 1)"
REMOVED_DESC="$(find_desc_at "$p1x" "$p1y")"
printf 'REMOVED_DESC=[%s]\n' "$REMOVED_DESC"

# 8.png: hold app at place 0 to open its menu.
read -r cx0 cy0 <<< "$(place_xy 0)"
adb shell input motionevent DOWN "$cx0" "$cy0"
sleep 1.5
adb exec-out screencap -p > shots/8.png
adb shell input motionevent UP "$cx0" "$cy0"
sleep 1

# Tap row 1 ("Editar pantalla de inicio") of the menu.
menu_left=$(( cx0 - $(dp 125) ))
(( menu_left < $(dp 12) )) && menu_left=$(dp 12)
menu_top=$(( cy0 + IS / 2 + $(dp 10) ))
adb shell input tap $(( menu_left + $(dp 125) )) $(( menu_top + $(dp 25) ))
sleep 1.5
adb exec-out screencap -p > shots/9.png

# Drag app 0 over app 5.
read -r x0 y0 <<< "$(place_xy 0)"
read -r x5 y5 <<< "$(place_xy 5)"
adb shell input motionevent DOWN "$x0" "$y0"
sleep 0.6
for ((s=1; s<=8; s++)); do
  mx=$(( x0 + (x5 - x0) * s / 8 ))
  my=$(( y0 + (y5 - y0) * s / 8 ))
  adb shell input motionevent MOVE "$mx" "$my"
  sleep 0.15
done
sleep 0.8
adb exec-out screencap -p > shots/10.png
adb shell input motionevent UP "$x5" "$y5"
sleep 1.5
adb exec-out screencap -p > shots/11.png

# Badge of app at place 1 -> remove dialog -> confirm -> Listo.
read -r x1 y1 <<< "$(place_xy 1)"
badge_x=$(( x1 - IS / 2 + $(dp 4) ))
badge_y=$(( y1 - IS / 2 + $(dp 4) ))
adb shell input tap "$badge_x" "$badge_y"
sleep 1
adb exec-out screencap -p > shots/12.png
adb shell input tap $(( SW / 2 )) $(( SH / 2 + $(dp 35) ))
sleep 1
adb shell input tap $(( SW - SW * 55 / 1000 - $(dp 38) )) "$(dp 50)"
sleep 2
adb exec-out screencap -p > shots/13.png

# Arrangement must survive a cold restart.
dump_icons > shots/arr_13.txt
adb shell am force-stop dev.vellum.spike
sleep 2
adb shell am start -n dev.vellum.spike/.Look
sleep 8
adb exec-out screencap -p > shots/14.png
dump_icons > shots/arr_14.txt
if cmp -s shots/arr_13.txt shots/arr_14.txt; then
  echo "arrangement kept"
else
  echo "arrangement CHANGED"
  ARR_FAIL=1
fi

# A slow, long drag always turns one page, also on a slow emulator.
turn() {
  adb shell input swipe $((SW*85/100)) $((SH*6/10)) $((SW*10/100)) $((SH*6/10)) 900
  sleep 3
}
# The emulator has two home pages: one turn leads to the last one.
turn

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

# App Library at rest. The drag above ends short of it, so swipe once more.
turn
turn
adb exec-out screencap -p > shots/3.png

# Whole category: scroll down until a small grid shows.
for ((k=0; k<6; k++)); do
  [[ -n "$(find_center "Ver ")" ]] && break
  adb shell input swipe $((SW/2)) $((SH*7/10)) $((SW/2)) $((SH*4/10)) 900
  sleep 3
done
adb exec-out screencap -p > shots/3b.png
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

# 15.png: search the removed app by a word of its label and long-press its row.
word="$(printf '%s' "$REMOVED_DESC" | grep -o '[A-Za-z0-9]\+' | head -n1 | cut -c1-4 | tr 'A-Z' 'a-z')"
if [[ -n "$word" ]]; then
  tap_desc "Buscar en la Biblioteca de apps"
  sleep 2
  adb shell input text "$word"
  sleep 2
  pos="$(find_center "$REMOVED_DESC")"
  if [[ -n "$pos" ]]; then
    read -r rx ry <<< "$pos"
    adb shell input motionevent DOWN "$rx" "$ry"
    sleep 1.5
    adb exec-out screencap -p > shots/15.png
    adb shell input motionevent UP "$rx" "$ry"
    sleep 1
  fi
  adb shell input keyevent KEYCODE_BACK
  sleep 1
  adb shell input keyevent KEYCODE_BACK
  sleep 1
  adb shell input keyevent KEYCODE_BACK
  sleep 1
fi

# 16.png: category mid-opening, screenshot taken right after the tap.
grid_pos="$(find_center "Ver ")"
for ((k=0; k<6; k++)); do
  [[ -n "$grid_pos" ]] && break
  adb shell input swipe $((SW/2)) $((SH*7/10)) $((SW/2)) $((SH*4/10)) 900
  sleep 3
  grid_pos="$(find_center "Ver ")"
done
if [[ -n "$grid_pos" ]]; then
  read -r gx gy <<< "$grid_pos"
  adb shell input tap "$gx" "$gy"
  adb exec-out screencap -p > shots/16.png
  sleep 1
  adb shell input keyevent KEYCODE_BACK
  sleep 1
else
  echo "no small grid for 16"
fi

adb logcat -d > shots/logcat.txt

if grep -q "selfcheck ok" shots/logcat.txt; then
  echo "selfcheck ok"
else
  echo "selfcheck FAILED"
  grep -i "vellum" shots/logcat.txt || true
  SC_FAIL=1
fi

block="$(grep -A 30 "FATAL EXCEPTION" shots/logcat.txt || true)"
if printf '%s\n' "$block" | grep -q "Process: dev.vellum.spike"; then
  echo "==> crash detected in dev.vellum.spike" >&2
  printf '%s\n' "$block"
  exit 1
fi

echo "==> no crash in dev.vellum.spike"
if (( SC_FAIL != 0 || ARR_FAIL != 0 )); then
  exit 1
fi
exit 0
